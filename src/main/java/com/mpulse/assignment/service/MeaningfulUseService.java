package com.mpulse.assignment.service;

import com.mpulse.assignment.service.impl.MeaningfulUseServiceImpl;

import java.util.List;

public interface MeaningfulUseService {

    public List<MeaningfulUseServiceImpl.StateData> getMeaningfulUseData(String year);
}
