package com.example.model;

import java.io.Serializable;

public class CategoryNode implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String name;
    private long count;

    public CategoryNode(String name, long count) {
        this.name = name;
        this.count = count;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}