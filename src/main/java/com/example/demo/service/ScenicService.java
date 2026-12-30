package com.example.demo.service;

import com.example.demo.dao.ScenicDao;
import com.example.demo.entity.ScenicSpot;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScenicService {

    private final ScenicDao scenicDao;

    public ScenicService(ScenicDao scenicDao) {
        this.scenicDao = scenicDao;
    }

    public List<ScenicSpot> listAll() {
        return scenicDao.findAll();
    }
}
