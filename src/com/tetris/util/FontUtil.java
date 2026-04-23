package com.tetris.util;

import java.awt.*;

public final class FontUtil {
    private FontUtil() {}

    private static Font caachedBase = null;

    public static Font get(float size, int style){
        if (caachedBase == null) {
            caachedBase = loadCustomFont();
        }
        return caachedBase.deriveFont(style, size);
    }

    private static Font loadCustomFont(){
        try{
            Font f = Font.createFont(Font.TRUETYPE_FONT, FontUtil.class.getResourceAsStream("/fonts/Poppins-Bold.ttf"));
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            return f;
        } catch (Exception e) {
            return new Font("SansSerif",Font.PLAIN,12);
        }
    }
}
