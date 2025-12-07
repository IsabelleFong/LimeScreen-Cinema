package com.isabelle.cinema.pojo.dto;

import java.util.List;

public class LockRequestDTO {
    private List<Long> showtimeSeatIds;

    public List<Long> getShowtimeSeatIds() {
        return showtimeSeatIds;
    }

    public void setShowtimeSeatIds(List<Long> showtimeSeatIds) {
        this.showtimeSeatIds = showtimeSeatIds;
    }
}
