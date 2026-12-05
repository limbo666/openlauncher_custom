package com.nwd.radio.service;

import com.nwd.radio.service.RadioCallback;
import com.nwd.radio.service.data.Frequency;
import com.nwd.radio.service.data.RadioPoint;

interface RadioFeature {
    void setCurrentFrequency(int i, byte b, int i2);
    @nullable Frequency getCurrentFrequency();
    void seek(boolean z);
    void search(boolean z);
    void changeBand();
    void AMS();
    void INTRO();
    void setNearOn(boolean z);
    boolean isNearOn();
    boolean isHasStrero();
    void setStreroOn(boolean z);
    boolean isStreroOn();
    void setRadioBackServiceOn(boolean z);
    boolean isRadioBackServiceOn();
    void setRDSState(byte b, boolean z);
    boolean getRDSState(int i);
    void setPTYType(byte b);
    byte getPTYType();
    byte getPrefabPTYType();
    void saveCurrentFrequency(byte b);
    @nullable Frequency[] getPrefabFrequency();
    @nullable RadioPoint[] getRadioPoint();
    byte getRadioState();
    void registCallback(RadioCallback radioCallback);
    void unRegistCallback(RadioCallback radioCallback);
    void prefeb(boolean z);
    void sendRadioCommand(byte b, byte b2);
    @nullable String getRtMessage();
    int getRadioType();
    int getCurrentScanState();
}

