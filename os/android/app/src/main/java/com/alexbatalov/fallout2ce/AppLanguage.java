package com.alexbatalov.fallout2ce;

import android.content.Context;
import android.content.res.Configuration;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

// The app's native screens follow the same language as the installed game.
// In-game text already follows [system] language through game_charset.cc;
// this makes the import guide, file import, save list and problem dialogs
// switch together instead of staying in the phone's locale.
final class AppLanguage {
    private AppLanguage() {
    }

    static String tagForGameLanguage(String language) {
        if (language == null) {
            return "en";
        }
        switch (language.toLowerCase(Locale.ROOT)) {
        case "english":
            return "en";
        case "chinese":
        case "chs":
            return "zh-CN";
        case "cht":
        case "traditional-chinese":
            return "zh-TW";
        case "russian":
            return "ru";
        default:
            return "";
        }
    }

    static Context wrap(Context base) {
        String language = null;
        File game = base.getExternalFilesDir(null);
        if (game != null) {
            File config = new File(game, GameFiles.CONFIG);
            if (config.isFile()) {
                try {
                    String value = GameSaves.configValue(GameFiles.readText(config), "system", "language");
                    if (value != null && !value.isEmpty()) {
                        language = value;
                    }
                } catch (IOException ignored) {
                    // The default locale remains when the config is unreadable.
                }
            }
        }

        if (language == null) {
            return base;
        }
        String tag = tagForGameLanguage(language);
        if (tag.isEmpty()) {
            return base;
        }
        Locale locale = Locale.forLanguageTag(tag);
        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.setLocale(locale);
        return base.createConfigurationContext(configuration);
    }

    static String uiFontAsset(Context context) {
        String tag = context.getResources().getConfiguration().getLocales().get(0).toLanguageTag();
        return uiFontAssetForLanguageTag(tag);
    }

    static String uiFontAssetForLanguageTag(String tag) {
        if (tag.startsWith("zh-TW") || tag.startsWith("zh-HK") || tag.startsWith("zh-MO")) {
            return "ce.dat/fonts/cjk/NotoSansTC.ttf";
        }
        if (tag.startsWith("zh")) {
            return "ce.dat/fonts/cjk/NotoSansSC.ttf";
        }
        return "ce.dat/fonts/PTM55FT.ttf";
    }
}
