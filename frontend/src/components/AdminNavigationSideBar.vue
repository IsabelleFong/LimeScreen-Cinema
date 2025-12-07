<script setup lang="ts">
    import { ref, watch } from 'vue';
    import { useRoute, useRouter } from 'vue-router';
    import { useAuthStore } from '../stores/auth';

    const route = useRoute();
    const router = useRouter();

    const isMoviesExpanded = ref(false);
    const isShowtimesExpanded = ref(false);
    const isBookingsExpanded = ref(false);
    const isUsersExpanded = ref(false);
    const isHallsExpanded = ref(false);
    const isSettingsExpanded = ref(false);
    const auth = useAuthStore();

    // Automatically expand the submenu when on a matching page
    watch(() => route.path, (newPath) => {
        isMoviesExpanded.value = newPath.startsWith('/admin/movies');
    }, { immediate: true });

    watch(() => route.path, (newPath) => {
        isShowtimesExpanded.value = newPath.startsWith('/admin/showtimes');
    }, { immediate: true });

    watch(() => route.path, (newPath) => {
        isBookingsExpanded.value = newPath.startsWith('/admin/bookings')
    }, { immediate: true});

    watch(() => route.path, (newPath) => {
        isUsersExpanded.value = newPath.startsWith('/admin/users')
    }, { immediate: true});

    watch(() => route.path, (newPath) => {
        isHallsExpanded.value = newPath.startsWith('/admin/halls')
    }, { immediate: true});

    watch(() => route.path, (newPath) => {
        isSettingsExpanded.value = newPath.startsWith('/admin/settings')
    }, { immediate: true})

    function toggleMoviesMenu() {
        isMoviesExpanded.value = !isMoviesExpanded.value;
    }

    function toggleShowtimesMenu() {
        isShowtimesExpanded.value = !isShowtimesExpanded.value;
    }

    function toggleBookingsMenu() {
        isBookingsExpanded.value = !isBookingsExpanded.value;
    }

    function toggleUsersMenu() {
        isUsersExpanded.value = !isUsersExpanded.value;
    }

    function toggleHallsMenu() {
        isHallsExpanded.value = !isHallsExpanded.value;
    }

    function toggleSettingsMenu() {
        isSettingsExpanded.value = !isSettingsExpanded.value;
    }

    const handleLogout = () => {
        auth.logout();       // clear token + userId
        router.push('/login'); // redirect to login page
    };
</script>

<template>
    <nav class="sidebar">
        <RouterLink to="/admin" class="navbar-brand menu-heading"><img src="../assets/logo-admin.png" id="logo-admin"></RouterLink>
        <ul class="nav flex-column">
            <li class="nav-item">
                <a href="#moviesMenu" class="nav-link" data-bs-toggle="collapse" data-bs-target="#moviesSubMenu" :aria-expanded="isMoviesExpanded" @click="toggleMoviesMenu" aria-controls="moviesSubMenu" id="moviesButton">Movies</a>
                <div id="moviesSubMenu" class="collapse" :class="{ show: isMoviesExpanded }">
                    <ul id="moviesMenu" class="nav flex-column submenu">
                        <li>
                            <RouterLink to="/admin/movies" class="nav-link sub-nav-link" exact-active-class="active" id="movieListButton">Movie List</RouterLink>
                        </li>
                        <li>
                            <RouterLink to="/admin/movies/add" class="nav-link sub-nav-link" exact-active-class="active">Add Movie</RouterLink>
                        </li>
                    </ul>
                </div>
            </li>
            <li class="nav-item">
                <a href="#showtimesMenu" class="nav-link" data-bs-toggle="collapse" data-bs-target="#showtimesSubMenu" :aria-expanded="isShowtimesExpanded" @click="toggleShowtimesMenu" aria-controls="showtimesSubMenu">Showtimes</a>
                <div id="showtimesSubMenu" class="collapse" :class="{ show: isShowtimesExpanded }">
                    <ul id="showtimesMenu" class="nav flex-column submenu">
                        <li>
                            <RouterLink to="/admin/showtimes" class="nav-link sub-nav-link" exact-active-class="active">Showtime List</RouterLink>
                        </li>
                        <li>
                            <RouterLink to="/admin/showtimes/add" class="nav-link sub-nav-link" exact-active-class="active">Add Showtime</RouterLink>
                        </li>
                    </ul>
                </div>
            </li>
            <li class="nav-item">
                <a href="#bookingsMenu" class="nav-link" data-bs-toggle="collapse" data-bs-target="#bookingsSubMenu" :aria-expanded="isBookingsExpanded" @click="toggleBookingsMenu" aria-controls="bookingsSubMenu">Bookings</a>
                <div id="bookingsSubMenu" class="collapse" :class="{ show: isBookingsExpanded }">
                    <ul id="bookingsMenu" class="nav flex-column submenu">
                        <li>
                            <RouterLink to="/admin/bookings" class="nav-link sub-nav-link" exact-active-class="active">Booking List</RouterLink>
                        </li>
                        <li>
                            <RouterLink to="/admin/bookings/add" class="nav-link sub-nav-link" exact-active-class="active">Add Booking</RouterLink>
                        </li>
                    </ul>   
                </div>
            </li>
            <li class="nav-item">
                <a href="#usersMenu" class="nav-link" data-bs-toggle="collapse" data-bs-target="#usersSubMenu" :aria-expanded="isUsersExpanded" @click="toggleUsersMenu" aria-controls="usersSubMenu">Users</a>   
                <div id="usersSubMenu" class="collapse" :class="{ show: isUsersExpanded }">
                    <ul id="usersMenu" class="nav flex-column submenu">
                        <li>
                            <RouterLink to="/admin/users" class="nav-link sub-nav-link" exact-active-class="active">User List</RouterLink>
                        </li>
                        <li>
                            <RouterLink to="/admin/users/add" class="nav-link sub-nav-link" exact-active-class="active">Add User</RouterLink>
                        </li>   
                    </ul>
                </div>
            </li>
            <li class="nav-item">
                <a href="#hallsMenu" class="nav-link" data-bs-toggle="collapse" data-bs-target="#hallsSubMenu" :aria-expanded="isHallsExpanded" @click="toggleHallsMenu" aria-controls="hallsSubMenu">Halls</a>   
                <div id="hallsSubMenu" class="collapse" :class="{ show: isHallsExpanded }">
                    <ul id="hallsMenu" class="nav flex-column submenu">
                        <li>
                            <RouterLink to="/admin/halls" class="nav-link sub-nav-link" exact-active-class="active">Hall List</RouterLink>
                        </li>
                        <li>
                            <RouterLink to="/admin/halls/add" class="nav-link sub-nav-link" exact-active-class="active">Add Hall</RouterLink>
                        </li>   
                    </ul>
                </div>
            </li>
            <li class="nav-item">
                <a href="#settingsMenu" class="nav-link" data-bs-toggle="collapse" data-bs-target="#settingsSubMenu" :aria-expanded="isSettingsExpanded" @click="toggleSettingsMenu" aria-controls="settingsSubMenu">Settings</a>   
                <div id="settingsSubMenu" class="collapse" :class="{ show: isSettingsExpanded }">
                    <ul id="settingsMenu" class="nav flex-column submenu">
                        <li>
                            <RouterLink to="/admin/settings/my-account" class="nav-link sub-nav-link" exact-active-class="active">My Account</RouterLink>
                        </li>
                        <li>
                            <RouterLink to="/admin/settings/change-password" class="nav-link sub-nav-link" exact-active-class="active">Change Password</RouterLink>
                        </li>
                    </ul>
                </div>
            </li>
            <li class="nav-item">
                <button @click="handleLogout" class="nav-link">Logout</button>
            </li>
        </ul>
    </nav>
</template>

<style scoped>
    nav.sidebar {
        width: 250px;
        height: 100vh;
        position: fixed;
        top: 0;
        left: 0;
        background-color: #212529;
        color: white;
        padding-top: 20px;
    }

    .menu-heading{
        padding-left: 15px;
        font-size: 1.5rem;
        font-weight: bold;
    }

    .submenu {
        padding-left: 20px;
        background-color: #2f353b;
    }

    .nav-link {
        color: white !important;
        font-weight: bold;
    }

    .sub-nav-link {
        font-weight: normal;
        color: rgba(255, 255, 255, 0.659) !important;
    }

    .sub-nav-link.active {
        color: greenyellow !important;
        font-weight: bold;
    }

    .nav-item {
        margin-top: 10px;
    }

    #logo-admin {
        max-width: 200px;
    }

</style>