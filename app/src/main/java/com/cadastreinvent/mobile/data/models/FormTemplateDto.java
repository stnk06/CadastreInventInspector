package com.cadastreinvent.mobile.data.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FormTemplateDto {

    @SerializedName("category")
    private String category;

    @SerializedName("fields")
    private List<FormFieldDto> fields;

    public String getCategory() {
        return category;
    }

    public List<FormFieldDto> getFields() {
        return fields;
    }

    public static class FormFieldDto {
        @SerializedName("id")
        private String id;

        @SerializedName("type")
        private String type;

        @SerializedName("label")
        private String label;

        @SerializedName("options")
        private List<String> options;

        @SerializedName("required")
        private boolean required;

        public String getId() {
            return id;
        }

        public String getType() {
            return type;
        }

        public String getLabel() {
            return label;
        }

        public List<String> getOptions() {
            return options;
        }

        public boolean isRequired() {
            return required;
        }
    }
}