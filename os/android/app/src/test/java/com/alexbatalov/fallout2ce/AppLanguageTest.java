package com.alexbatalov.fallout2ce;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AppLanguageTest {
    @Test
    public void languageTagFollowsTheGame() {
        assertEquals("en", AppLanguage.tagForGameLanguage("english"));
        assertEquals("zh-CN", AppLanguage.tagForGameLanguage("chinese"));
        assertEquals("zh-CN", AppLanguage.tagForGameLanguage("chs"));
        assertEquals("zh-TW", AppLanguage.tagForGameLanguage("cht"));
        assertEquals("zh-TW", AppLanguage.tagForGameLanguage("traditional-chinese"));
        assertEquals("ru", AppLanguage.tagForGameLanguage("russian"));
        assertEquals("", AppLanguage.tagForGameLanguage("klingon"));
    }
}
