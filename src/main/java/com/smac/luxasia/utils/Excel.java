package com.smac.luxasia.utils;

import org.apache.poi.ss.usermodel.Sheet;

import java.util.List;

public class Excel {
    private List<Sheet> sheets;

    public List<Sheet> getSheets() {
        return sheets;
    }

    public void setSheets(List<Sheet> sheets) {
        this.sheets = sheets;
    }
}
