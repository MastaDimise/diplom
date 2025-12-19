package ru.netology.graphics.image;

public class TextColorSchemaImpl implements TextColorSchema {
    @Override
    public char convert (int color){
        char[] symbols = new char[]{'#', '$', '@', '%', '*', '+', '-', '\''};
        int index = color * (symbols.length - 1) / 255;
        return symbols[index];
    }
}
