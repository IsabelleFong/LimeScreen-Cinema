<script setup lang="ts">
  import { useRoute } from "vue-router";
  import { computed } from "vue";

  const route = useRoute();

  const isGreyBackground = computed(() => {
    return route.path === "/" || 
          route.path === "/home" || 
          route.path.startsWith("/movies") ||
          route.path.startsWith("/showtimes") ||
          route.path === "/booking-status" ||
          route.path === "/my-bookings" ||
          route.path === "/my-profile";
  });
</script>

<template>
  <div :class="{ 'grey-background': isGreyBackground }">
    <router-view />
  </div>
</template>


<style scoped>
  .grey-background {
    background: linear-gradient(180deg, #212529, #1c1f22, #000000);
    color: white;
    min-height: 100vh;
  }
</style>
