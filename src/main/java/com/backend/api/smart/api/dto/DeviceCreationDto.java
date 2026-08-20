package com.backend.api.smart.api.dto;

import org.springframework.lang.NonNull;

public class DeviceCreationDto {
    @NonNull
    String name;
    Boolean isMain;

    public DeviceCreationDto() {}

    public DeviceCreationDto(@NonNull String name, Boolean isMain) {
        this.name = name;
        this.isMain = isMain;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Boolean getIsMain() { return isMain; }
    public void setIsMain(Boolean isMain) { this.isMain = isMain; }
}
