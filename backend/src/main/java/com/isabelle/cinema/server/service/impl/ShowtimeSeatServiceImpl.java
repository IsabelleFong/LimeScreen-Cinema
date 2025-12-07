package com.isabelle.cinema.server.service.impl;

import com.isabelle.cinema.common.exception.ShowtimeSeatNotFoundException;
import com.isabelle.cinema.pojo.dto.LockRequestDTO;
import com.isabelle.cinema.pojo.dto.ShowtimeSeatDTO;
import com.isabelle.cinema.pojo.entity.ShowtimeSeatEntity;
import com.isabelle.cinema.server.mapper.SeatMapper;
import com.isabelle.cinema.server.mapper.ShowtimeSeatMapper;
import com.isabelle.cinema.server.mapper.struct.ShowtimeSeatMapperStruct;
import com.isabelle.cinema.server.service.ShowtimeSeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.xml.crypto.Data;
import java.util.List;

@Service
public class ShowtimeSeatServiceImpl implements ShowtimeSeatService  {

    @Autowired
    private ShowtimeSeatMapper showtimeSeatMapper;

    @Autowired
    private ShowtimeSeatMapperStruct showtimeSeatMapperStruct;

    @Autowired
    private SeatMapper seatMapper;

    @Override
    public List<ShowtimeSeatDTO> findByShowtimeId(Long showtimeId) {
        try {
            // get all seats for the showtime with the given showtime id
            List<ShowtimeSeatEntity> showtimeSeatEntities = showtimeSeatMapper.selectByShowtimeId(showtimeId);
            // check if the seats exists for the showtime
            if (showtimeSeatEntities.isEmpty()) {
                throw new ShowtimeSeatNotFoundException("No showtime seats found for showtime with id: "
                        + showtimeId + " in database");
            } else {
                // convert seat entity list to seat dto list
                List<ShowtimeSeatDTO> showtimeSeatDTOs = showtimeSeatMapperStruct.toDTOList(showtimeSeatEntities);
                for (ShowtimeSeatDTO showtimeSeatDTO : showtimeSeatDTOs) {
                    showtimeSeatDTO.setSeatRow(seatMapper.selectSeatRowBySeatId(showtimeSeatDTO.getSeatId()));
                    showtimeSeatDTO.setSeatNumber(seatMapper.selectSeatNumberBySeatId(showtimeSeatDTO.getSeatId()));
                }
                return showtimeSeatDTOs;
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve showtime seats for showtime with id: "
                    + showtimeId + " from database");
        }
    }

    @Override
    @Transactional
    public boolean lockSeat(LockRequestDTO lockRequestDTO) {
        try {
            // get list of showtime seat ids
            List<Long> showtimeSeatIds = lockRequestDTO.getShowtimeSeatIds();
            for (Long seatId: showtimeSeatIds) {
                // get showtime seat entity from database
                ShowtimeSeatEntity showtimeSeatEntity = showtimeSeatMapper.selectOne(seatId);
                // check whether the showtime seat entity exists
                if (showtimeSeatEntity == null) {
                    throw new ShowtimeSeatNotFoundException("Showtime seat with id: " + seatId +
                            " does not exists in database");
                } else {
                    // update status to locked + timestamp
                    showtimeSeatMapper.updateStatusToLocked(seatId);
                    showtimeSeatMapper.updateLockedAt(seatId);
                }
            }
            return true;
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to update status of seat(s) to 'locked' & timestamp");
        }
    }

    @Override
    @Transactional
    public boolean unlockSeat(LockRequestDTO lockRequestDTO) {
        try {
            // get list of showtime seat ids
            List<Long> showtimeSeatIds = lockRequestDTO.getShowtimeSeatIds();
            for (Long seatId: showtimeSeatIds) {
                // get showtime seat entity from database
                ShowtimeSeatEntity showtimeSeatEntity = showtimeSeatMapper.selectOne(seatId);
                // check whether the showtime seat entity exists
                if (showtimeSeatEntity == null) {
                    throw new ShowtimeSeatNotFoundException("Showtime seat with id: " + seatId +
                            " does not exists in database");
                } else {
                    // update status to available
                    showtimeSeatMapper.updateStatusToAvailable(seatId);
                }
            }
            return true;
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to update status of seat(s) to 'available'");
        }
    }

    @Component
    public class SeatUnlockScheduler {

        @Autowired
        private ShowtimeSeatMapper showtimeSeatMapper;

        @Scheduled(fixedRate = 60_000) // runs every 1 minute
        public void unlockExpiredSeats() {
            showtimeSeatMapper.unlockExpiredSeats();
        }
    }


}
