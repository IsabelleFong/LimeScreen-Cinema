<script setup lang="ts">

</script>

<template>
    <div id="message-container">
        <img src="../assets/logo.png" alt="logo" id="logo-image" class="d-block mx-auto mb-3">
        <div class="w-50 mx-auto p-5" id="message-box">
            <div class="mb-4 text-center">
                <h1>Registration Successful! 🎉🎉</h1>
            </div>
            <div class="text-center">
                <img src="../assets/registration-successful.png" alt="green tick" class="mb-4" id="green-tick-image">
            </div>
            <div class="text-center">
                <p>Congratulations, your account has been created successfully.</p>
                <p>You can now <router-link to="/login">login</router-link> to your account.</p>
            </div>
        </div>
    </div>
</template>

<style>
    #message-container {
        background-color: #212529;
        height: 100vh;
        padding-top: 50px;
    }

    #message-box {
        background-color: whitesmoke;
        border-radius: 10px;
    }

    #logo-image {
        max-width: 300px;
    }

    #green-tick-image {
        width: 100px;
    }
</style>