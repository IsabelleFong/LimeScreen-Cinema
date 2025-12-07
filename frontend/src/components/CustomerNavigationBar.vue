<script setup lang="ts">
    import { useRouter } from 'vue-router';
    import { useAuthStore } from '../stores/auth';

    const router = useRouter();
    const auth = useAuthStore();

    const handleLogout = () => {
        auth.logout();       // clear token + userId
        router.push('/login'); // redirect to login page
    };
</script>

<template>
  <nav class="navbar navbar-expand-lg navbar-dark bg-dark p-3">
    <RouterLink to="/home" class="navbar-brand"><img src="../assets/logo.png" id="logo"></RouterLink>
    <button class="navbar-toggler" type="button" data-toggle="collapse" data-target="#navbarNav" aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="navbarNav">
      <ul class="navbar-nav ms-auto">
        <li class="nav-item">
          <RouterLink to="/movies" class="nav-link" exact-active-class="active">Movies</RouterLink>
        </li>
        <li class="nav-item">
          <RouterLink to="/my-bookings" class="nav-link" exact-active-class="active">My Bookings</RouterLink>
        </li>
        <li class="nav-item">
          <RouterLink to="/my-profile" class="nav-link" exact-active-class="active">My Profile</RouterLink>
        </li>
        <li class="nav-item">
          <RouterLink to="/login" class="nav-link" v-if="!auth.token" >Log In</RouterLink>
        </li>
        <li class="nav-item">
            <button @click="handleLogout" class="nav-link" v-if="auth.token">Logout</button>
        </li>
      </ul>
    </div>
  </nav>
</template>

<style scoped>
  nav {
    position: sticky;
    top: 0;
    z-index: 1000; /* keeps it above other content */
    background: #fff; /* prevent transparency overlap */
  }
  
  .nav-link {
    color: white !important;
    font-size: 18px;
  }

  .nav-link.active {
    color: greenyellow !important;
    font-weight: bold;
  }

  #logo {
    width: 120px;
  }
</style>