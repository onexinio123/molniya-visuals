package com.molniya.visuals.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Сериализуемое состояние одного модуля. */
public class ModuleConfig {
    public boolean enabled = false;
    public int x = 10, y = 10;           // позиция HUD (в пикселях GUI)
    public float scale = 1.0f;
    public Map<String, Double> numbers = new HashMap<>();   // слайдеры
    public Map<String, String> colors  = new HashMap<>();   // "#RRGGBB"
    public List<String> list = new ArrayList<>();           // списки строк (например, слова фильтра)
}
