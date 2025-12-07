<script setup lang="ts">
    import { ref } from 'vue';
    import { useRouter } from 'vue-router';
    import axios from 'axios';
    import { useAuthStore } from '../stores/auth';

    const router = useRouter();
    const username = ref('');
    const password = ref('');
    const errorMessage = ref('');
    const auth = useAuthStore();

    const handleLogin = async () => {
        try {
            const response = await axios.post('http://localhost:8080/login', {
                username: username.value,
                password: password.value
            })

            if (response.status === 200) {
                auth.setToken(response.data.data.token);
                auth.setUserId(response.data.data.userid);
                auth.setRole(response.data.data.role);
                if (response.data.data.role === "ADMIN") {
                    router.push('/admin');
                } else if (response.data.data.role == "CUSTOMER") {
                    router.push('/home')
                }
            }
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 401) {
                    errorMessage.value = error.response.data.msg;
                } else {
                    errorMessage.value = 'An error occurred. Please try again later.';
                }
            } else {
                errorMessage.value = 'An error occurred. Please try again later.';
            }
        }
    }

</script>

<template>
    <div class="d-flex vh-100">
        <!-- Left image section -->
        <div class="col-6 d-none d-md-block" id="login-image">
    </div>

    <!-- Right login form -->
    <div class="col-6 d-flex p-5" id="login-form">
      <div class="w-100" id="form-wrapper">
        <img src="../assets/logo.png" alt="Logo" id="logo" class="d-block mx-auto">
        <hr class="mb-5">
        <div v-if="errorMessage" class="alert alert-danger alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ errorMessage }}
        </div>
        <form @submit.prevent="handleLogin">
            <div class="mb-4">
                <input type="text" class="form-control" placeholder="Username" v-model="username" required />
            </div>
            <div class="mb-5">
                <input type="password" class="form-control" placeholder="Password" v-model="password" required />
            </div>
            <button type="submit" class="btn btn-primary w-100 p-2 mb-4" id="login-button">Login</button>
            <div id="register-prompt">
                <p>Don't have an account? <router-link to="/register" id="register-link">Register here</router-link>.</p>
            </div>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
    #login-form {
        padding-top: 150px !important;
        justify-content: center;
        background-color: #212529;
    }

    #form-wrapper {
        max-width: 400px;
    }

    #logo {
        max-width: 250px;
        
    }

    #login-button {
        font-weight: bold;
    }

    #login-image {
        background-image: url(../src/assets/login.png);
        background-size: cover;
        background-position: center;
    }

    hr {
        color: white;
    }

    #register-prompt {
        color: white;
    }

    #register-link {
        color: greenyellow;
    }
    
</style>
