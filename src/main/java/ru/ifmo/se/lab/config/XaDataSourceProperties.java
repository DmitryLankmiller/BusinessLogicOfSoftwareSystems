package ru.ifmo.se.lab.config;

import lombok.Data;

@Data
public class XaDataSourceProperties {
    private String url;
    private String username;
    private String password;
}
