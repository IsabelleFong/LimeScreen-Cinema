<script setup lang="ts">
    import { ref } from 'vue';
    import { useRouter } from 'vue-router';
    import axios from 'axios';

    const router = useRouter();
    const name = ref('');
    const email = ref('');
    const gender = ref('');
    const dateOfBirth = ref('');
    const username = ref('');
    const password = ref('');
    const termsAndConditions = ref(false);
    const errorMessage = ref('');

    const handleRegister = async () => {
        try {           
            const response = await axios.post('http://localhost:8080/register', {
                username: username.value,
                password: password.value,
                name: name.value,
                email: email.value,
                sex: gender.value,
                dateOfBirth: dateOfBirth.value,
                role: 'CUSTOMER'
            })
            
            if (response.status === 201) {
                router.push('/registration-successful');
            }

        } catch (error) {
            window.scrollTo(0, 0);

            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 400) {
                    errorMessage.value = error.response.data.msg;
                } else {
                    errorMessage.value = 'An error occurred. Please try again later.';
                }
            } else {
                errorMessage.value = 'An error occurred. Please try again later.';
            }
        }
    };

</script>

<template> 
    <div id="register-form">
        <img src="../assets/logo.png" alt="logo" id="logo-image" class="d-block mx-auto mb-3">
        <div id="form-wrapper">
            <div class="mb-4">
                <h1 class="text-center">Create a new account</h1>
            </div>
            <div
                v-if="errorMessage"
                class="alert alert-danger alert-top animate__animated animate__slideInDown text-center mb-4"
                role="alert">
                {{ errorMessage }}
            </div>
            <form @submit.prevent="handleRegister">
                <div class="mb-5">
                    <h4>Personal Details</h4>
                    <hr>
                    <div class="mb-3">
                        <label for="name" class="form-label">Name</label>
                        <input type="text" name="name" id="name" class="form-control" v-model="name" required>
                    </div>
                    <div class="mb-3">
                        <label for="email" class="form-label">Email</label>
                        <input type="email" name="email" id="email" class="form-control" v-model="email" required>
                    </div>
                    <div class="mb-3">
                        <label for="gender" class="form-label">Gender</label>
                        <select name="gender" id="gender" class="form-select" v-model="gender" required>
                            <option value="" disabled selected>Select Category</option>
                            <option value="M">Male</option>
                            <option value="F">Female</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="date-of-birth" class="form-label">Date of Birth</label>
                        <input type="date" name="date-of-birth" id="date-of-birth" class="form-control" v-model="dateOfBirth" required>
                    </div>
                </div>
                <div class="mb-5">
                    <h4>Account Details</h4>
                    <hr>
                    <div class="mb-3">
                        <label for="username" class="form-label">Username</label>
                        <input type="text" name="username" id="username" class="form-control" v-model="username" required>
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">Password</label>
                        <input type="password" name="password" id="password" class="form-control" v-model="password" required>
                    </div>
                </div>
                <div class="mb-4 form-check">
                    <input type="checkbox" name="terms-and-conditions" id="terms-and-conditions" class="form-check-input" v-model="termsAndConditions" required>
                    <label for="terms-and-conditions" class="form-check-label">I read and agree to the <router-link to="./terms-and-conditions" id="terms-and-conditions-button">Terms and Conditions</router-link></label>
                </div>
                <button type="submit" class="btn btn-primary w-100 p-2 mb-3" id="register-button">Register</button>
                <div id="login-prompt">
                    <p>Already have an account? <router-link to="/login" id="login-button">Log in</router-link>.</p>
                </div>
            </form>
        </div>
    </div>
    
</template>

<style scoped>
    #register-form {
        background-color: #212529;
        padding: 50px 0px;
    }

    #form-wrapper {
        width: 50%;
        background-color: whitesmoke;
        border-radius: 10px;
        margin: auto;
        padding: 50px 100px;
    }

    #logo-image {
        max-width: 300px;
    }

    #register-button {
        font-weight: bold;
    }
</style>