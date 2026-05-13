package com.cadastreinvent.mobile.ui.tasks;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.cadastreinvent.mobile.R;
import com.cadastreinvent.mobile.data.api.ApiClient;
import com.cadastreinvent.mobile.data.api.InspectionApi;
import com.cadastreinvent.mobile.data.local.AppDatabase;
import com.cadastreinvent.mobile.data.local.entities.ActionLogEntity;
import com.cadastreinvent.mobile.data.local.entities.ActionType;
import com.cadastreinvent.mobile.data.local.entities.ObservationEntity;
import com.cadastreinvent.mobile.data.local.entities.SyncStatus;
import com.cadastreinvent.mobile.data.models.FormTemplateDto;
import com.cadastreinvent.mobile.data.storage.SecureStorage;
import com.cadastreinvent.mobile.workers.StatusSyncWorker;
import com.cadastreinvent.mobile.workers.SyncWorker;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InspectionFormFragment extends Fragment {

    private String taskId;
    private Spinner categorySpinner;
    private LinearLayout dynamicFormContainer;

    private List<FormTemplateDto> currentTemplates;
    private final Map<String, View> fieldViewsMap = new HashMap<>();
    private JSONObject prefillData = new JSONObject();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            taskId = getArguments().getString("taskId");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inspection_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (taskId == null) {
            Toast.makeText(requireContext(), "Ошибка: ID задачи не передан", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(view).popBackStack();
            return;
        }

        MaterialToolbar formToolbar = view.findViewById(R.id.formToolbar);
        categorySpinner = view.findViewById(R.id.categorySpinner);
        dynamicFormContainer = view.findViewById(R.id.dynamicFormContainer);
        MaterialButton saveFormButton = view.findViewById(R.id.saveFormButton);

        formToolbar.setNavigationOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        String[] categories = {
                "Обычное обследование",
                "Оценка физического состояния",
                "Выявлено расхождение",
                "Самозастрой / Нарушение"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                renderDynamicForm(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        saveFormButton.setOnClickListener(v -> saveObservation(view));

        io.reactivex.rxjava3.core.Single.fromCallable(() -> {
                    AppDatabase db = AppDatabase.getInstance(requireContext());
                    return db.taskDao().getTaskById(taskId);
                })
                .subscribeOn(io.reactivex.rxjava3.schedulers.Schedulers.io())
                .observeOn(io.reactivex.rxjava3.android.schedulers.AndroidSchedulers.mainThread())
                .subscribe(task -> {
                    if (task != null && task.getCurrentCharacteristicsJson() != null) {
                        try {
                            prefillData = new JSONObject(task.getCurrentCharacteristicsJson());
                        } catch (Exception ignored) {}
                    }
                    fetchAndCacheTemplates();
                }, error -> {
                    fetchAndCacheTemplates();
                });
    }

    private void fetchAndCacheTemplates() {
        try {
            SecureStorage secureStorage = new SecureStorage(requireContext());
            InspectionApi api = ApiClient.getInstance(secureStorage).createService(InspectionApi.class);

            api.getFormTemplates().enqueue(new Callback<List<FormTemplateDto>>() {
                @Override
                public void onResponse(Call<List<FormTemplateDto>> call, Response<List<FormTemplateDto>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        currentTemplates = response.body();
                        saveTemplatesToCache(currentTemplates);
                        renderDynamicForm(categorySpinner.getSelectedItemPosition());
                    } else {
                        loadTemplatesFromCache();
                    }
                }

                @Override
                public void onFailure(Call<List<FormTemplateDto>> call, Throwable t) {
                    loadTemplatesFromCache();
                }
            });
        } catch (Exception e) {
            loadTemplatesFromCache();
        }
    }

    private void saveTemplatesToCache(List<FormTemplateDto> templates) {
        if (getActivity() == null) return;
        SharedPreferences prefs = requireActivity().getSharedPreferences("FormConfig", Context.MODE_PRIVATE);
        prefs.edit().putString("TemplatesJson", new Gson().toJson(templates)).apply();
    }

    private void loadTemplatesFromCache() {
        if (getActivity() == null) return;
        SharedPreferences prefs = requireActivity().getSharedPreferences("FormConfig", Context.MODE_PRIVATE);
        String json = prefs.getString("TemplatesJson", null);
        if (json != null) {
            Type listType = new TypeToken<List<FormTemplateDto>>(){}.getType();
            currentTemplates = new Gson().fromJson(json, listType);
            renderDynamicForm(categorySpinner.getSelectedItemPosition());
        } else {
            Toast.makeText(requireContext(), "Внимание: Нет сети и кэш шаблонов пуст. Форма недоступна.", Toast.LENGTH_LONG).show();
        }
    }

    private String getBackendCategoryKey(int spinnerPosition) {
        switch (spinnerPosition) {
            case 0: return "BoundaryVerification";
            case 1: return "ConditionAssessment";
            case 2: return "DiscrepancyFound";
            case 3: return "IllegalConstruction";
            default: return "BoundaryVerification";
        }
    }

    private void renderDynamicForm(int spinnerPosition) {
        dynamicFormContainer.removeAllViews();
        fieldViewsMap.clear();

        if (currentTemplates == null) return;

        String targetCategory = getBackendCategoryKey(spinnerPosition);
        FormTemplateDto activeTemplate = null;

        for (FormTemplateDto template : currentTemplates) {
            if (targetCategory.equals(template.getCategory())) {
                activeTemplate = template;
                break;
            }
        }

        if (activeTemplate == null || activeTemplate.getFields() == null) return;

        for (FormTemplateDto.FormFieldDto field : activeTemplate.getFields()) {
            View fieldView = createViewForField(field);
            if (fieldView != null) {
                dynamicFormContainer.addView(fieldView);
                fieldViewsMap.put(field.getId(), fieldView);
            }
        }
    }

    private String getCaseInsensitivePrefillValue(String key) {
        if (key == null) return "";
        for (java.util.Iterator<String> it = prefillData.keys(); it.hasNext(); ) {
            String existingKey = it.next();
            if (existingKey.equalsIgnoreCase(key)) {
                return prefillData.optString(existingKey, "");
            }
        }
        return "";
    }

    private View createViewForField(FormTemplateDto.FormFieldDto field) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 64);

        String prefillValue = getCaseInsensitivePrefillValue(field.getId());

        switch (field.getType()) {
            case "boolean":
                MaterialCheckBox checkBox = new MaterialCheckBox(requireContext());
                checkBox.setLayoutParams(params);
                checkBox.setText(field.getLabel());
                checkBox.setTextSize(16f);
                checkBox.setTag(field.isRequired());
                if (!prefillValue.isEmpty()) {
                    checkBox.setChecked("true".equalsIgnoreCase(prefillValue));
                }
                return checkBox;

            case "select":
                LinearLayout selectContainer = new LinearLayout(requireContext());
                selectContainer.setOrientation(LinearLayout.VERTICAL);
                selectContainer.setLayoutParams(params);

                TextView label = new TextView(requireContext());
                label.setText(field.getLabel() + (field.isRequired() ? " *" : ""));
                label.setTextColor(android.graphics.Color.parseColor("#64748B"));
                label.setPadding(4, 0, 0, 16);
                selectContainer.addView(label);

                Spinner spinner = new Spinner(requireContext());
                spinner.setBackgroundResource(android.R.drawable.btn_dropdown);
                spinner.setMinimumHeight(140);
                spinner.setTag(field.isRequired());

                if (field.getOptions() != null) {
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, field.getOptions());
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinner.setAdapter(adapter);

                    if (!prefillValue.isEmpty()) {
                        int position = adapter.getPosition(prefillValue);
                        if (position >= 0) {
                            spinner.setSelection(position);
                        }
                    }
                }
                selectContainer.addView(spinner);
                return selectContainer;

            case "number":
            case "text":
            default:
                TextInputLayout inputLayout = new TextInputLayout(requireContext(), null, com.google.android.material.R.style.Widget_MaterialComponents_TextInputLayout_OutlinedBox);
                inputLayout.setLayoutParams(params);
                inputLayout.setHint(field.getLabel() + (field.isRequired() ? " *" : ""));
                inputLayout.setTag(field.isRequired());

                TextInputEditText editText = new TextInputEditText(inputLayout.getContext());
                if ("number".equals(field.getType())) {
                    editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                } else {
                    editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
                    editText.setMinLines(2);
                    editText.setMaxLines(5);
                }

                if (!prefillValue.isEmpty() && !prefillValue.equals("null")) {
                    editText.setText(prefillValue);
                }

                inputLayout.addView(editText);
                return inputLayout;
        }
    }

    private void saveObservation(View fragmentView) {
        JSONObject resultJson = new JSONObject();

        try {
            for (Map.Entry<String, View> entry : fieldViewsMap.entrySet()) {
                String key = entry.getKey();
                View view = entry.getValue();

                if (view instanceof MaterialCheckBox) {
                    resultJson.put(key, ((MaterialCheckBox) view).isChecked());
                } else if (view instanceof LinearLayout) {
                    Spinner spinner = null;
                    LinearLayout container = (LinearLayout) view;
                    for (int i = 0; i < container.getChildCount(); i++) {
                        if (container.getChildAt(i) instanceof Spinner) {
                            spinner = (Spinner) container.getChildAt(i);
                            break;
                        }
                    }

                    if (spinner != null) {
                        boolean isRequired = spinner.getTag() != null && (boolean) spinner.getTag();
                        Object selectedItem = spinner.getSelectedItem();
                        if (selectedItem != null && !selectedItem.toString().isEmpty()) {
                            resultJson.put(key, selectedItem.toString());
                        } else if (isRequired) {
                            Toast.makeText(requireContext(), "Заполните обязательные выпадающие списки", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                } else if (view instanceof TextInputLayout) {
                    TextInputLayout til = (TextInputLayout) view;
                    TextInputEditText et = (TextInputEditText) til.getEditText();
                    boolean isRequired = til.getTag() != null && (boolean) til.getTag();

                    String text = et != null && et.getText() != null ? et.getText().toString().trim() : "";

                    if (isRequired && text.isEmpty()) {
                        til.setError("Поле обязательно");
                        return;
                    } else {
                        til.setError(null);
                    }

                    resultJson.put(key, text);
                }
            }
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Ошибка валидации формы: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        final String finalJson = resultJson.toString();
        final int selectedCategory = categorySpinner.getSelectedItemPosition();
        final String appLocalId = UUID.randomUUID().toString();

        io.reactivex.rxjava3.core.Completable.fromAction(() -> {
                    AppDatabase db = AppDatabase.getInstance(requireContext());

                    ObservationEntity observation = new ObservationEntity(
                            appLocalId,
                            taskId,
                            selectedCategory,
                            finalJson,
                            System.currentTimeMillis(),
                            SyncStatus.PENDING
                    );

                    db.observationDao().insertObservation(observation);

                    ActionLogEntity action = new ActionLogEntity(taskId, ActionType.OBSERVATION, appLocalId, System.currentTimeMillis(), SyncStatus.PENDING);
                    db.actionLogDao().insertActionLog(action);

                    Constraints constraints = new Constraints.Builder()
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build();

                    OneTimeWorkRequest statusReq = new OneTimeWorkRequest.Builder(StatusSyncWorker.class)
                            .setConstraints(constraints).build();

                    OneTimeWorkRequest syncReq = new OneTimeWorkRequest.Builder(SyncWorker.class)
                            .setConstraints(constraints).build();

                    WorkManager.getInstance(requireContext())
                            .beginUniqueWork("InspectionSyncChain", ExistingWorkPolicy.REPLACE, statusReq)
                            .then(syncReq)
                            .enqueue();
                })
                .subscribeOn(io.reactivex.rxjava3.schedulers.Schedulers.io())
                .observeOn(io.reactivex.rxjava3.android.schedulers.AndroidSchedulers.mainThread())
                .subscribe(
                        () -> {
                            if (getContext() != null) {
                                Toast.makeText(requireContext(), "Акт сохранен. Ожидает синхронизации.", Toast.LENGTH_LONG).show();
                                Navigation.findNavController(fragmentView).popBackStack();
                            }
                        },
                        error -> {
                            if (getContext() != null) {
                                Toast.makeText(requireContext(), "Ошибка записи в БД: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                );
    }
}