package com.skillbox.data.model;


import java.util.List;


public interface Commentable {
    List<String> getComments();
    void setComments(List<String> comments);
}