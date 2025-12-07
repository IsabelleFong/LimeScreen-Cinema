package com.isabelle.cinema.server.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.common.exception.BookingNotFoundException;
import com.isabelle.cinema.common.exception.SeatEntityNotFoundException;
import com.isabelle.cinema.pojo.dto.*;
import com.isabelle.cinema.pojo.entity.*;
import com.isabelle.cinema.server.mapper.*;
import com.isabelle.cinema.server.mapper.struct.BookingMapperStruct;
import com.isabelle.cinema.server.mapper.struct.SeatMapperStruct;
import com.isabelle.cinema.server.mapper.struct.ShowtimeMapperStruct;
import com.isabelle.cinema.server.service.BookingService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingMapperStruct bookingMapperStruct;

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private ShowtimeMapper showtimeMapper;

    @Autowired
    private ShowtimeMapperStruct showtimeMapperStruct;

    @Autowired
    private ShowtimeSeatMapper showtimeSeatMapper;

    @Autowired
    private SeatMapperStruct seatMapperStruct;

    @Autowired
    private BookingSeatMapper bookingSeatMapper;

    @Autowired
    private HallMapper hallMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public BookingResponseDTO create(BookingRequestDTO bookingRequestDTO) {
        try {
            // create booking entity from bookingRequestDTO
            BookingEntity bookingEntity = new BookingEntity();
            bookingEntity.setUserId(bookingRequestDTO.getUserId());
            bookingEntity.setShowtimeId(bookingRequestDTO.getShowtimeId());
            bookingEntity.setTotalPrice(bookingRequestDTO.getTotalPrice());

            // set create date
            bookingEntity.setCreateDate(LocalDate.now());

            // create new booking in database
            bookingMapper.create(bookingEntity);

            // convert booking entity to booking dto
            BookingDTO bookingDTO = bookingMapperStruct.toDTO(bookingEntity);
            bookingDTO.setUsername(userMapper.selectUsernameByUserId(bookingDTO.getUserId()));

            // get showtime entity using showtime id
            ShowtimeEntity showtimeEntity = showtimeMapper.selectOne(bookingRequestDTO.getShowtimeId());

            // convert showtime entity to showtime dto
            ShowtimeDTO showtimeDTO = showtimeMapperStruct.toDTO(showtimeEntity);
            showtimeDTO.setHallName(hallMapper.selectHallNameById(showtimeDTO.getHallId()));
            showtimeDTO.setMovieTitle(movieMapper.selectTitleById(showtimeDTO.getMovieId()));

//            // get list of booked seats
            List<Long> showtimeSeatIds = bookingRequestDTO.getShowtimeSeatIds();
//
//            // get booking id
            Long bookingId = bookingEntity.getId();

            // list for seat entity
            ArrayList<SeatEntity> seatEntities = new ArrayList<>();

            for (Long showtimeSeatId : showtimeSeatIds) {
                BookingSeatEntity bookingSeatEntity = new BookingSeatEntity();
                bookingSeatEntity.setBookingId(bookingId);

                // get seat for the booking from database
                SeatEntity seatEntity = showtimeSeatMapper.selectSeatByShowtimeSeatId(showtimeSeatId);

                if (seatEntity == null) {
                    throw new SeatEntityNotFoundException("Seat not found in database");
                } else {
                    bookingSeatEntity.setSeatId(seatEntity.getId());

                    // create booking seats in database
                    bookingSeatMapper.create(bookingSeatEntity);

                    seatEntities.add(seatEntity);
                }
            }

            // convert booking seat entity list to booking seat dto list
            List<SeatDTO> seatDTOs = seatMapperStruct.toDTOList(seatEntities);

            // create booking response dto from booking entity and return it
            return new BookingResponseDTO(bookingDTO, showtimeDTO, seatDTOs);

        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to create booking in database " + e.getMessage());
        }
    }

    @Override
    public boolean updateBillId(BillUpdateRequestDTO billUpdateRequestDTO) {
        try{
            // get booking entity from database
            BookingEntity bookingEntity = bookingMapper.selectOne(billUpdateRequestDTO.getBookingId());
            // check whether the booking entity exists
            if (bookingEntity == null) {
                throw new BookingNotFoundException("Booking with id: " + billUpdateRequestDTO.getBookingId() +
                        " does not exists in database");
            } else {
                // update bill id to booking
                bookingMapper.updateBillId(billUpdateRequestDTO.getBookingId(), billUpdateRequestDTO.getBillplzId());
                return true;
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to update bill id to booking in database " + e.getMessage());
        }
    }

    @Override
    public BookingResponseDTO findOne(Long bookingId) {
        try {
            // get booking with given booking id
            BookingEntity bookingEntity = bookingMapper.selectOne(bookingId);
            // check if booking exists in database
            if (bookingEntity == null) {
                throw new BookingNotFoundException("Booking with booking id: " + bookingId + " does not exists");
            } else {
                // convert booking entity to booking dto and return it
                BookingDTO bookingDTO = bookingMapperStruct.toDTO(bookingEntity);

                // set booking dto
                bookingDTO.setUsername(userMapper.selectUsernameByUserId(bookingDTO.getUserId()));
                // set showtime dto
                ShowtimeEntity showtimeEntity = showtimeMapper.selectOne(bookingDTO.getShowtimeId());
                ShowtimeDTO showtimeDTO = showtimeMapperStruct.toDTO(showtimeEntity);
                showtimeDTO.setMovieTitle(movieMapper.selectTitleById(showtimeDTO.getMovieId()));
                showtimeDTO.setHallName(hallMapper.selectHallNameById(showtimeDTO.getHallId()));
                // set seat dto
                List<SeatEntity> seatEntities = bookingSeatMapper.selectSeatByBookingId(bookingDTO.getId());
                List<SeatDTO> seatDTOs = seatMapperStruct.toDTOList(seatEntities);

                // create booking response dto
                return new BookingResponseDTO(bookingDTO, showtimeDTO, seatDTOs);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve booking with booking id: " + bookingId + " from the database");
        }
    }

    @Override
    public PageInfo<BookingResponseDTO> findByUserId(Long userId, int page, int size) {
        PageHelper.startPage(page, size);
        try {
            // get booking by user id
            List<BookingEntity> bookingEntities = bookingMapper.selectByUserId(userId);

            // check if booking(s) exists in database
            if (bookingEntities.isEmpty()) {
                throw new BookingNotFoundException("No bookings found for user with user id: " + userId + " in database");
            } else {
                // convert booking entity list to booking dto list
                List<BookingDTO> bookingDTOs = bookingMapperStruct.toDTOList(bookingEntities);

                // array list for booking response dto
                ArrayList<BookingResponseDTO> bookingResponseDTOs = new ArrayList<>();

                // set booking dto, showtime dto, and seat dto to booking response dto
                for (BookingDTO bookingDTO : bookingDTOs) {
                    // set booking dto
                    bookingDTO.setUsername(userMapper.selectUsernameByUserId(bookingDTO.getUserId()));

                    // set showtime dto
                    ShowtimeEntity showtimeEntity = showtimeMapper.selectOne(bookingDTO.getShowtimeId());
                    ShowtimeDTO showtimeDTO = showtimeMapperStruct.toDTO(showtimeEntity);
                    showtimeDTO.setMovieTitle(movieMapper.selectTitleById(showtimeDTO.getMovieId()));
                    showtimeDTO.setPosterURL(movieMapper.selectPosterURLById(showtimeDTO.getMovieId()));
                    showtimeDTO.setHallName(hallMapper.selectHallNameById(showtimeDTO.getHallId()));

                    // set seat dto
                    List<SeatEntity> seatEntities = bookingSeatMapper.selectSeatByBookingId(bookingDTO.getId());
                    List<SeatDTO> seatDTOs = seatMapperStruct.toDTOList(seatEntities);

                    // create booking response dto and add to array list
                    BookingResponseDTO bookingResponseDTO = new BookingResponseDTO(bookingDTO, showtimeDTO, seatDTOs);
                    bookingResponseDTOs.add(bookingResponseDTO);
                }

                // return pagination details
                return new PageInfo<>(bookingResponseDTOs);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve booking(s) for user with user id: " + userId + " from database");
        }
    }

    @Override
    public PageInfo<BookingResponseDTO> findAll(int page, int size) {
        PageHelper.startPage(page, size);
        try {
            // get bookings
            List<BookingEntity> bookingEntities = bookingMapper.selectAll();
            // check if booking(s) exists in database
            if (bookingEntities.isEmpty()) {
                throw new BookingNotFoundException("No bookings found in database");
            } else {
                // Wrap entities into PageInfo first
                PageInfo<BookingEntity> pageInfo = new PageInfo<>(bookingEntities);

                // convert booking entity list to booking dto list
                List<BookingDTO> bookingDTOs = bookingMapperStruct.toDTOList(bookingEntities);

                // array list for booking response dto
                ArrayList<BookingResponseDTO> bookingResponseDTOs = new ArrayList<>();

                // set booking dto, showtime dto, and seat dto to booking response dto
                for (BookingDTO bookingDTO : bookingDTOs) {
                    // set booking dto
                    bookingDTO.setUsername(userMapper.selectUsernameByUserId(bookingDTO.getUserId()));

                    // set showtime dto
                    ShowtimeEntity showtimeEntity = showtimeMapper.selectOne(bookingDTO.getShowtimeId());
                    ShowtimeDTO showtimeDTO = showtimeMapperStruct.toDTO(showtimeEntity);
                    showtimeDTO.setMovieTitle(movieMapper.selectTitleById(showtimeDTO.getMovieId()));
                    showtimeDTO.setHallName(hallMapper.selectHallNameById(showtimeDTO.getHallId()));

                    // set seat dto
                    List<SeatEntity> seatEntities = bookingSeatMapper.selectSeatByBookingId(bookingDTO.getId());
                    List<SeatDTO> seatDTOs = seatMapperStruct.toDTOList(seatEntities);

                    // create booking response dto and add to array list
                    BookingResponseDTO bookingResponseDTO = new BookingResponseDTO(bookingDTO, showtimeDTO, seatDTOs);
                    bookingResponseDTOs.add(bookingResponseDTO);
                }

                // Build a new PageInfo<BookingResponseDTO> with the same metadata
                PageInfo<BookingResponseDTO> dtoPageInfo = new PageInfo<>();
                BeanUtils.copyProperties(pageInfo, dtoPageInfo); // copies pagination metadata
                dtoPageInfo.setList(bookingResponseDTOs);

                return dtoPageInfo;
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve booking(s) from database");
        }
    }

    @Override
    @Transactional
    public boolean updateBookingStatus(BookingStatusUpdateRequestDTO bookingStatusUpdateRequestDTO) {
        try{
            // get booking entity from database
            BookingEntity bookingEntity = bookingMapper.selectByBillplzId(bookingStatusUpdateRequestDTO.getBillplzId());
            // check whether the booking entity exists
            if (bookingEntity == null) {
                throw new BookingNotFoundException("Booking with id: " + bookingStatusUpdateRequestDTO.getBillplzId() +
                        " does not exists in database");
            } else {
                // update booking status
                bookingMapper.updateBookingStatus(bookingStatusUpdateRequestDTO.getBillplzId(), bookingStatusUpdateRequestDTO.getBookingStatus());

                // update showtime seat status

                // get booking seats -> showtime seats
                List<SeatEntity> seatEntities = bookingSeatMapper.selectSeatByBookingId(bookingEntity.getId());
                for (SeatEntity seatEntity : seatEntities) {
                    ShowtimeSeatEntity showtimeSeatEntity = showtimeSeatMapper.selectShowtimeSeatBySeatId(seatEntity.getId());
                    // set showtime seat status to "booked"/"available"
                    if (Objects.equals(bookingStatusUpdateRequestDTO.getBookingStatus(), "completed")) {
                        showtimeSeatMapper.updateStatusToBooked(showtimeSeatEntity.getId());
                    } else if (Objects.equals(bookingStatusUpdateRequestDTO.getBookingStatus(), "failed")) {
                        showtimeSeatMapper.updateStatusToAvailable(showtimeSeatEntity.getId());
                    }

                }
                return true;
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to update booking status to booking in database: " + e.getMessage());
        }
    }
}
