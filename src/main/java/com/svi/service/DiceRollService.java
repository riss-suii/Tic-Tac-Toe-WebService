package com.svi.service;

import com.svi.dto.request.DiceRollRequest;
import com.svi.dto.response.DiceRollResponse;

public interface DiceRollService {
    DiceRollResponse roll(DiceRollRequest request);
}
