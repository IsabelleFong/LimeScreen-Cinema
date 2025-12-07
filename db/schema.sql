CREATE DATABASE IF NOT EXISTS cinema;


-- //////// USER TABLE ///////////

CREATE TABLE IF NOT EXISTS cinema.user (
	id bigint AUTO_INCREMENT PRIMARY KEY,
	username varchar(15) UNIQUE,
	password varchar(15),
	name varchar(30),
	email varchar(30),
	sex char(1),
	date_of_birth date,
	role varchar(15),
	create_date date,
	modify_date date,
	create_id bigint,
	modify_id bigint
);

-- //////// MOVIE TABLE ///////////

CREATE TABLE IF NOT EXISTS cinema.movie(
	id bigint AUTO_INCREMENT PRIMARY KEY,
	title varchar(50),
	genre varchar(15),
	duration int,
	release_date date,
	description varchar(500),
	poster_url varchar(500),
	ticket_price decimal(5, 2),
	create_date date,
	modify_date date,
	create_id bigint,
	modify_id bigint
);

-- //////// HALL TABLE ///////////

CREATE TABLE IF NOT EXISTS cinema.hall (
	id bigint AUTO_INCREMENT PRIMARY KEY,
	name varchar(15),
	total_rows int,
	seats_per_row int,
	create_date date,
	modify_date date,
	create_id bigint,
	modify_id bigint
);

-- //////// SHOWTIME TABLE ///////////

CREATE TABLE IF NOT EXISTS cinema.showtime (
	id bigint AUTO_INCREMENT PRIMARY KEY,
	movie_id bigint,
	hall_id bigint,
	show_date date,
	show_time time,
	create_date date,
	modify_date date,
	create_id bigint,
	modify_id bigint,
	FOREIGN KEY (movie_id) REFERENCES cinema.movie(id),
	FOREIGN KEY (hall_id) REFERENCES cinema.hall(id)
);

-- //////// SEAT TABLE ///////////

CREATE TABLE IF NOT EXISTS cinema.seat (
	id bigint AUTO_INCREMENT PRIMARY KEY,
	hall_id bigint,
	seat_row char(1),
	seat_number int,
	FOREIGN KEY (hall_id) REFERENCES cinema.hall(id)
);

-- //////// SHOWTIME SEAT TABLE ///////////

CREATE TABLE IF NOT EXISTS cinema.showtime_seat (
	id bigint PRIMARY KEY AUTO_INCREMENT,
	showtime_id bigint,
	seat_id bigint,
	status ENUM('available', 'locked', 'booked') DEFAULT 'available',
	locked_at TIMESTAMP,
	FOREIGN KEY (showtime_id) REFERENCES cinema.showtime(id),
	FOREIGN KEY (seat_id) REFERENCES cinema.seat(id)
);

-- //////// BOOKING TABLE ///////////

CREATE TABLE IF NOT EXISTS cinema.booking (
	id bigint PRIMARY KEY AUTO_INCREMENT,
	user_id bigint,
	showtime_id bigint,
	total_price decimal(10, 2),
	create_date date,
	create_id bigint,
	billplz_id varchar(20),
	status ENUM('completed', 'failed', 'pending') DEFAULT 'pending',
	FOREIGN KEY (user_id) REFERENCES cinema.user(id),
	FOREIGN KEY (showtime_id) REFERENCES cinema.showtime(id)
);

-- //////// BOOKING SEAT TABLE ///////////

CREATE TABLE IF NOT EXISTS cinema.booking_seat (
	id bigint PRIMARY KEY AUTO_INCREMENT,
	booking_id bigint,
	seat_id bigint,
	FOREIGN KEY (booking_id) REFERENCES cinema.booking(id),
	FOREIGN KEY (seat_id) REFERENCES cinema.seat(id)
);

-- //////// PAYMENT TABLE ///////////


CREATE TABLE IF NOT EXISTS cinema.payment (
	id bigint PRIMARY KEY AUTO_INCREMENT,
	billplz_id varchar(20),
	collection_id varchar(8),
	user_id bigint,
	amount decimal(10, 2),
	payment_datetime varchar(40),
	FOREIGN KEY (user_id) REFERENCES cinema.user(id)
);
