package com.example.galandec.ui.pendant;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class PendantViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public PendantViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is pendant fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}