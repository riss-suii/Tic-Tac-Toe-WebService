package com.svi.service;

import com.svi.dto.request.SignalRequest;
import com.svi.dto.response.SignalResponse;

public interface SignalService {
    SignalResponse rematch(String key, SignalRequest request);

    SignalResponse leave(String key, SignalRequest request);

    SignalResponse signals(String key, Integer round);
}
