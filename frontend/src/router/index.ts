import { createRouter, createWebHistory } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import LoginPage from '../views/LoginPage.vue';
import HomePage from '../views/HomePage.vue';
import RegisterPage from '../views/RegisterPage.vue';
import TermsAndConditionsPage from '../views/TermsAndConditionsPage.vue';
import RegistrationSuccessfulPage from '../views/RegistrationSuccessfulPage.vue';
import MoviesPage from '../views/MoviesPage.vue';
import AddMoviesPage from '../views/AdminMoviesPage.vue';
import AddShowtimesPage from '../views/AdminShowtimesPage.vue';
import BookingsPage from '../views/AdminBookingsPage.vue';
import AdminHomePage from '../views/AdminHomePage.vue';
import AdminUsersPage from '../views/AdminUsersPage.vue';
import AdminAddMoviePage from '../views/AdminAddMoviePage.vue';
import AdminAddShowtimePage from '../views/AdminAddShowtimePage.vue';
import AdminAddBookingPage from '../views/AdminAddBookingPage.vue';
import AdminAddUserPage from '../views/AdminAddUserPage.vue';
import AdminMyAccountPage from '../views/AdminMyAccountPage.vue';
import AdminHallsPage from '../views/AdminHallsPage.vue';
import AdminAddHallPage from '../views/AdminAddHallPage.vue';
import AdminChangePasswordPage from '../views/AdminChangePasswordPage.vue';
import AdminViewBookingPage from '../views/AdminViewBookingPage.vue';
import AdminEditMoviePage from '../views/AdminEditMoviePage.vue';
import AdminEditShowtimePage from '../views/AdminEditShowtimePage.vue';
import AdminEditUserPage from '../views/AdminEditUserPage.vue';
import AdminEditHallPage from '../views/AdminEditHallPage.vue';
import MovieDetailsPage from '../views/MovieDetailsPage.vue';
import MovieSeatSelectionPage from '../views/MovieSeatSelectionPage.vue';
import BookingStatusPage from '../views/BookingStatusPage.vue';
import MyBookingsPage from '../views/MyBookingsPage.vue';
import MyProfilePage from '../views/MyProfilePage.vue';


const routes = [
    // {
    //     path: '/home',
    //     name: 'Home',
    //     component: HomePage,
    // },
    {
        path: '/home',
        redirect: '/movies'
    },
    {
        path: '/',
        redirect: '/home'
    },
    {
        path: '/login',
        name: 'Login',
        component: LoginPage
    },
    {
        path: '/register',
        name: 'Register',
        component: RegisterPage
    },
    {
        path: '/terms-and-conditions',
        name: 'TermsAndConditions',
        component: TermsAndConditionsPage
    },
    {
        path: '/registration-successful',
        name: 'RegistrationSuccessful',
        component: RegistrationSuccessfulPage
    },
    {
        path: '/movies',
        name: 'Movies',
        component: MoviesPage
    },
    {
        path: '/admin/movies',
        name: 'AddMovies',
        component: AddMoviesPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/showtimes',
        name: 'AddShowtimes',
        component: AddShowtimesPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/bookings',
        name: 'Bookings',
        component: BookingsPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin',
        name: 'AdminHome',
        component: AdminHomePage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/users',
        name: 'AdminUsers',
        component: AdminUsersPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/movies/add',
        name: 'AdminAddMovie',
        component: AdminAddMoviePage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/showtimes/add',
        name: 'AdminAddShowtime',
        component: AdminAddShowtimePage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/bookings/add',
        name: 'AdminAddBooking',
        component: AdminAddBookingPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/users/add',
        name: 'AdminAddUser',
        component: AdminAddUserPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/settings/my-account',
        name: 'MyAccount',
        component: AdminMyAccountPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/halls',
        name: 'AdminHalls',
        component: AdminHallsPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/halls/add',
        name: 'AdminAddHall',
        component: AdminAddHallPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/settings/change-password',
        name: 'AdminChangePassword',
        component: AdminChangePasswordPage,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/bookings/view/:id',
        name: 'AdminViewBooking',
        component: AdminViewBookingPage,
        props: true,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/movies/edit/:id',
        name: 'AdminEditMovie',
        component: AdminEditMoviePage,
        props: true,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/showtimes/edit/:id',
        name: "AdminEditShowtime",
        component: AdminEditShowtimePage,
        props: true,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/users/edit/:id',
        name: "AdminEditUser",
        component: AdminEditUserPage,
        props: true,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/halls/edit/:id',
        name: "AdminEditHall",
        component: AdminEditHallPage,
        props: true,
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/movies/:id',
        name: "MovieDetails",
        component: MovieDetailsPage,
        props: true,
    },
    {
        path: '/showtimes/:id',
        name: "MovieSeatSelection",
        component: MovieSeatSelectionPage,
        props: true,
    },
    {
        path: '/booking-status',
        name: "BookingStatus",
        component: BookingStatusPage,
        meta: { requiresAuth: true, requiresCustomer: true }
    },
    {
        path: '/my-bookings',
        name: "MyBookings",
        component: MyBookingsPage,
        meta: { requiresAuth: true, requiresCustomer: true }
    },
    {
        path: '/my-profile',
        name: "MyProfile",
        component: MyProfilePage,
        meta: { requiresAuth: true, requiresCustomer: true }
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

// Step 2: Add navigation guard
router.beforeEach((to, from, next) => {
    const auth = useAuthStore()

    if (to.meta.requiresAuth && !auth.token) {
        next({ name: 'Login' })
    } else if (to.meta.requiresAdmin && auth.role === 'CUSTOMER') {
        next({ name: 'Home' }) // redirect non-admin users
    } else if (to.meta.requiresCustomer && auth.role === 'ADMIN') {
        next({ name: 'AdminHome' }) // redirect non-admin users
    } else {
        next()
    }
})


export default router;
