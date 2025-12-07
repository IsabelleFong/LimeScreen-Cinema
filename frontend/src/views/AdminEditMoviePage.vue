<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { useAuthStore } from '../stores/auth';
    import { ref, onMounted } from 'vue';
    import { useRoute } from 'vue-router';

    const route = useRoute();
    const movieId = Number(route.params.id);

    const title = ref('');
    const genre = ref('');
    const duration = ref('');
    const releaseDate = ref('');
    const description = ref('');
    const ticketPrice = ref('');
    const posterURL = ref('');
    const existingPosterURL = ref('');
    const auth = useAuthStore();
    const errorMessage = ref('');
    const successMessage = ref('');
    const previewUrl = ref<string | null>(null);
    const fileInput = ref<HTMLInputElement | null>(null);
    const selectedFile = ref<File | null>(null);
    const movie = ref();

    // fetch existing movie
    async function fetchMovie() {
      try {
          const response = await axios.get(`http://localhost:8080/movies/${movieId}`, {
            headers: { Authorization: `Bearer ${auth.token}` }
          });
          if (response.status === 200) {
            movie.value = response.data.data;
            title.value = movie.value.title;
            genre.value = movie.value.genre;
            duration.value = movie.value.duration;
            releaseDate.value = movie.value.releaseDate; // assume YYYY-MM-DD string
            description.value = movie.value.description;
            ticketPrice.value = movie.value.ticketPrice;
            posterURL.value = movie.value.posterURL;
            existingPosterURL.value = movie.value.posterURL;
            previewUrl.value = movie.value.posterURL;
          }
      } catch (err) {
          errorMessage.value = 'Failed to load movie details.';
      }
    }

    const handleFileChange = (event: Event) => {
      const target = event.target as HTMLInputElement;
      const file = target.files?.[0] ?? null;

      if (file) {
          if (!file.type.startsWith('image/')) {
            alert('Please select a valid image file');
            return;
          }
          const maxSize = 5 * 1024 * 1024;
          if (file.size > maxSize) {
            alert('File size must be less than 5MB');
            return;
          }
          selectedFile.value = file;

          const reader = new FileReader();
            reader.onload = (e) => {
            previewUrl.value = e.target?.result as string;
          };
          reader.readAsDataURL(file);
      }
    };

    const clearPreview = () => {
      previewUrl.value = null;
      if (fileInput.value) {
          fileInput.value.value = '';
      }
      selectedFile.value = null;
    };

    
    const handleUpdateMovie = async () => {
      try {
  
        // Inside handleUpdateMovie
        posterURL.value = existingPosterURL.value; // keep the current poster by default

        if (selectedFile.value) {
          try {
            const file = selectedFile.value;
            const cleanName = file.name
              .replace(/\s+/g, '-') // spaces → dashes
              .replace(/[^\w.-]/g, ''); // strip punctuation
            const safeName = encodeURIComponent(`poster-${Date.now()}-${cleanName}`);

            // ⚙️ Base URL (local vs deployed)
            const workerBase = 'http://localhost:8787';
            // const workerBase = 'https://YOUR-WORKER-NAME.YOUR_ACCOUNT.workers.dev';

            // Upload to Worker → R2
            await fetch(`${workerBase}/api/upload?key=${safeName}`, {
              method: 'PUT',
              headers: { 'Content-Type': file.type },
              body: file
            });

            // Replace the poster URL with the new uploaded one
            posterURL.value = `${workerBase}/images/${safeName}`;
          } catch (err) {
            errorMessage.value = 'Failed to upload new poster image.';
            return;
          }
        }

        const patchPayload: any[] = [];

        if (title.value !== movie.value.title) {
          patchPayload.push({ op: "replace", path: "/title", value: title.value });
        }
        if (genre.value !== movie.value.genre) {
          patchPayload.push({ op: "replace", path: "/genre", value: genre.value });
        }
        if (Number(duration.value) !== movie.value.duration) {
          patchPayload.push({ op: "replace", path: "/duration", value: Number(duration.value) });
        }
        if (releaseDate.value !== movie.value.releaseDate) {
          patchPayload.push({ op: "replace", path: "/releaseDate", value: new Date(releaseDate.value).toISOString().slice(0, 10) });
        }
        if (description.value !== movie.value.description) {
          patchPayload.push({ op: "replace", path: "/description", value: description.value });
        }
        if (Number(ticketPrice.value) !== Number(movie.value.ticketPrice)) {
          patchPayload.push({ op: "replace", path: "/ticketPrice", value: Number(ticketPrice.value) });
        }
        if (posterURL.value !== movie.value.posterURL) {
          patchPayload.push({ op: "replace", path: "/posterURL", value: posterURL.value });
        }

        if (patchPayload.length === 0) {
          return;
        }

        const response = await axios.patch(
          `http://localhost:8080/admin/movies/${movie.value.id}`,
          patchPayload,
          { 
            headers: { 
              "Content-Type": "application/json-patch+json",
              Authorization: `Bearer ${auth.token}`,
            } 
          }
        );
        
        if (response.status === 200) {
            successMessage.value = 'Movie Updated Successfully.';
        }
      } catch (error) {
        if (axios.isAxiosError(error) && error.response) {
              if (error.response.status === 400) {
                  errorMessage.value = error.response.data.msg;
              } else if (error.response.status === 403){
                  errorMessage.value = 'Session Expired. Please login again.';
              } else {
                  errorMessage.value = 'An error has occured.';
              }
          } else {
              errorMessage.value = 'An error has occured.';
          }
      }
    };

    onMounted(fetchMovie);
</script>

<template>
  <AdminNavigationSideBar />
  <div class="main-content">
    <h1>Edit Movie</h1>
    <div v-if="errorMessage" class="alert alert-danger text-center mb-4">{{ errorMessage }}</div>
    <div v-if="successMessage" class="alert alert-success text-center mb-4">{{ successMessage }}</div>

    <form class="form" @submit.prevent="handleUpdateMovie">
      <div class="form-group mb-3">
        <label for="movie-title" class="form-label">Title</label>
        <input type="text" id="movie-title" class="form-control" v-model="title" required />
      </div>

      <div class="form-group mb-3">
        <label for="movie-genre" class="form-label">Genre</label>
        <select id="movie-genre" class="form-control" v-model="genre" required>
          <option value="" disabled>- Select a movie genre -</option>
          <option value="Action">Action</option>
          <option value="Comedy">Comedy</option>
          <option value="Drama">Drama</option>
          <option value="Sci-Fi">Sci-Fi</option>
          <option value="Horror">Horror</option>
          <option value="Romance">Romance</option>
          <option value="Thriller">Thriller</option>
          <option value="Animation">Animation</option>
        </select>
      </div>

      <div class="form-group mb-3">
        <label for="movie-duration" class="form-label">Duration (min)</label>
        <input type="number" id="movie-duration" class="form-control" v-model="duration" required />
      </div>

      <div class="form-group mb-3">
        <label for="movie-release-date" class="form-label">Release Date</label>
        <input type="date" id="movie-release-date" class="form-control" v-model="releaseDate" required />
      </div>

      <div class="form-group mb-3">
        <label for="movie-description" class="form-label">Description</label>
        <textarea id="movie-description" class="form-control" v-model="description"></textarea>
      </div>

      <div class="form-group mb-3">
        <label for="movie-poster" class="form-label">Poster</label>
        <input type="file" id="movie-poster" class="form-control" accept="image/*" @change="handleFileChange" ref="fileInput" />
        <div v-if="previewUrl" class="mt-3 preview-container">
          <img :src="previewUrl" alt="Poster preview" class="poster-preview" />
          <button type="button" class="btn btn-sm btn-outline-danger mt-2" @click="clearPreview">Remove Image</button>
        </div>
      </div>

      <div class="form-group mb-4">
        <label for="movie-ticket-price" class="form-label">Ticket Price</label>
        <input type="number" id="movie-ticket-price" class="form-control" v-model="ticketPrice" required />
      </div>

      <button type="submit" class="btn btn-primary">Update Movie</button>
    </form>
  </div>
</template>

<style scoped>
    .main-content {
        margin-left: 250px;
        padding: 40px;
        background-color: whitesmoke;
        min-height: 100vh;
    }

    .main-content h1 {
        margin-left: 50px;
        margin-bottom: 20px;
    }
    
    .form {
        padding: 30px;
        margin: 0 50px;
        background-color: white;
        border-radius: 5px;
    }

    .preview-container {
        max-width: 300px;
    }

    .poster-preview {
        width: 100%;
        height: auto;
        max-height: 400px;
        object-fit: contain;
        border: 1px solid #dee2e6;
        border-radius: 0.375rem;
        box-shadow: 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075);
    }

    .poster-preview:hover {
        box-shadow: 0 0.25rem 0.5rem rgba(0, 0, 0, 0.15);
        transition: box-shadow 0.15s ease-in-out;
    }
</style>
