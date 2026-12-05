package com.nwd.radio.service;

import com.nwd.radio.service.data.Frequency;
import com.nwd.radio.service.data.RadioPoint;

interface RadioCallback {
    void notifyState(byte b);
    void notifyCurrentFrequency(byte b, int i, @nullable String str, int i2);
    void notifyNearOn(boolean z);
    void notifyStereo(boolean z);
    void notifyStereoOn(boolean z);
    void notifyRDSStateChange();
    void notifyCurrentPTYType(byte b);
    void notifyPrefabFrequency(in @nullable Frequency[] frequencyArr);
    void notifyPrefabPTYType(byte b);
    void notifyRadioPoint(in @nullable RadioPoint[] radioPointArr);
    void notifyCurrentIsTA(boolean z);
    void notifyRdsShowState(boolean z);
    void notifyRtMessage(@nullable String str);
    void notifyRadioScanState(int i);
}

