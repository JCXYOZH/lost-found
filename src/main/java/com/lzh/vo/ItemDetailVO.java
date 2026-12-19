package com.lzh.vo;

import java.util.List;

import com.lzh.model.Comment;
import com.lzh.model.Item;
import com.lzh.model.ItemImage;

public class ItemDetailVO {
    private Item item;
    private String categoryName;
    private String locationName;
    private String publisherNickname;
    private String maskedContact;
    private List<ItemImage> images = new java.util.ArrayList<ItemImage>();
    private List<Comment> comments = new java.util.ArrayList<Comment>();
    private boolean favorited = false;
    private List<ItemListVO> confirmedMatches = new java.util.ArrayList<ItemListVO>();

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public String getPublisherNickname() {
        return publisherNickname;
    }

    public void setPublisherNickname(String publisherNickname) {
        this.publisherNickname = publisherNickname;
    }

    public String getMaskedContact() {
        return maskedContact;
    }

    public void setMaskedContact(String maskedContact) {
        this.maskedContact = maskedContact;
    }

    public List<ItemImage> getImages() {
        return images;
    }

    public void setImages(List<ItemImage> images) {
        this.images = images;
    }

    public List<Comment> getComments() {
        return comments;
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public boolean getFavorited() {
        return favorited;
    }

    public void setFavorited(boolean favorited) {
        this.favorited = favorited;
    }

    public List<ItemListVO> getConfirmedMatches() {
        return confirmedMatches;
    }

    public void setConfirmedMatches(List<ItemListVO> confirmedMatches) {
        this.confirmedMatches = confirmedMatches;
    }
}
