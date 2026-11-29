package com.example.smmoney.views.lookups;

public class LookupItem {
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_ITEM = 1;
    public static final int TYPE_INFO = 2;

    private final int type;
    private final String key;
    private final String text;
    private int count = -1;

    public static LookupItem header(String headerTitle) {
        return new LookupItem(TYPE_HEADER, headerTitle, headerTitle);
    }

    public static LookupItem info(String message) {
        return new LookupItem(TYPE_INFO, message, message);
    }

    public static LookupItem item(String value) {
        return new LookupItem(TYPE_ITEM, value, value);
    }

    // Factory method retained for API completeness when key and displayText differ (no count attached)
    @SuppressWarnings("unused")
    public static LookupItem item(String key, String displayText) {
        return new LookupItem(TYPE_ITEM, key, displayText);
    }

    public static LookupItem item(String key, String displayText, int count) {
        LookupItem item = new LookupItem(TYPE_ITEM, key, displayText);
        item.setCount(count);
        return item;
    }

    public LookupItem(int type, String key, String text) {
        this.type = type;
        this.key = key;
        this.text = text;
    }

    // Getter retained for standard model encapsulation and API completeness
    @SuppressWarnings("unused")
    public int getType() {
        return type;
    }

    public String getKey() {
        return key;
    }

    public String getText() {
        return text;
    }

    public boolean isHeader() {
        return type == TYPE_HEADER;
    }

    public boolean isInfo() {
        return type == TYPE_INFO;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
