<script setup lang="ts">
    import CustomerNavigationBar from '../components/CustomerNavigationBar.vue';
    import { onMounted, ref} from "vue";
    import { useAuthStore } from '../stores/auth';
    import axios from "axios";

    const username = ref('');
    const name = ref('');
    const gender = ref('');
    const email = ref('');
    const dateOfBirth = ref('');
    const role = ref('');
    const auth = useAuthStore();
    const errorMessage = ref('');
    const successMessage = ref('');
    const account = ref();
    const oldPassword = ref('');
    const newPassword = ref('');
    const confirmPassword = ref('');

    async function fetchAccount() {
        try {
            const response = await axios.get(`http://localhost:8080/profile/${auth.userId}`, {
                headers: { Authorization: `Bearer ${auth.token}` }
            })

            if (response.status === 200) {
                account.value = response.data.data;
                username.value = account.value.username;
                name.value = account.value.name;
                gender.value = account.value.sex;
                email.value = account.value.email;
                dateOfBirth.value = account.value.dateOfBirth;
                role.value = account.value.role;
            } 
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 404) {
                    errorMessage.value = error.response.data.msg;
                } else {
                    errorMessage.value = 'Session Expired. Please login again.';
                }
            } else {
                errorMessage.value = 'An error occured.';
            }
        }
    }

    const handleUpdateAccount = async () => {
        try {
            const patchPayload: any[] = [];

            if (username.value != account.value.username) {
                patchPayload.push({ op: "replace", path: "/username", value: username.value })
            }
            if (name.value != account.value.name) {
                patchPayload.push({ op: "replace", path: "/name", value: name.value })
            }
            if (email.value != account.value.email) {
                patchPayload.push({ op: "replace", path: "/email", value: email.value })
            }
            if (gender.value != account.value.sex) {
                patchPayload.push({ op: "replace", path: "/sex", value: gender.value })
            }
            if (dateOfBirth.value != account.value.dateOfBirth) {
                patchPayload.push({ op: "replace", path: "/dateOfBirth", value: dateOfBirth.value })
            }

            if (patchPayload.length === 0) {
                return;
            }

            const response = await axios.patch(`http://localhost:8080/profile/${account.value.id}`,
                patchPayload,
                {
                    headers: {
                        "Content-Type": "application/json-patch+json",
                        Authorization: `Bearer ${auth.token}`,
                    }
                }
            );

            if (response.status === 200) {
                successMessage.value = 'Account Updated Successfully.';
            }
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 400) {
                    errorMessage.value = error.response.data.msg;
                } else if (error.response.status === 403) {
                    errorMessage.value = 'Session Expired. Please login again.';
                } else {
                    errorMessage.value = 'An error has occured.';
                }
            } else {
                errorMessage.value = 'An error has occured.';
            }
        }
    }

        const handleChangePassword = async () => {
        // Check if new password matches confirmation
        if (newPassword.value !== confirmPassword.value) {
            errorMessage.value = "New password and confirmation do not match.";
            successMessage.value = '';
            return;
        }

        try {
            const response = await axios.patch(`http://localhost:8080/profile/change-password/${auth.userId}`,
                {
                    oldPassword: oldPassword.value,
                    newPassword: newPassword.value
                },
                {
                    headers: {
                        "Content-Type": "application/json-patch+json",
                        Authorization: `Bearer ${auth.token}`,
                    }
                }
            );

            if (response.status === 200) {
                successMessage.value = 'Password Updated Successfully.';
            }
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 400) {
                    errorMessage.value = error.response.data.msg;
                } else if (error.response.status === 403) {
                    errorMessage.value = 'Session Expired. Please login again.';
                } else {
                    errorMessage.value = 'An error has occured.';
                }
            } else {
                errorMessage.value = 'An error has occured.';
            }
        }
    }

    onMounted(fetchAccount);

</script>
   
<template>
  <CustomerNavigationBar />

  <div class="main-content container">
    <!-- Alerts -->
    <div v-if="errorMessage" class="alert alert-danger animate__animated animate__slideInDown text-center mb-4" role="alert">
      {{ errorMessage }}
    </div>
    <div v-if="successMessage" class="alert alert-success animate__animated animate__slideInDown text-center mb-4" role="alert">
      {{ successMessage }}
    </div>

    <!-- Profile Section -->
    <div class="text-center mb-4">
      <h1>My Profile</h1>
    </div>

    <!-- Account Info Form -->
    <form @submit.prevent="handleUpdateAccount" class="profile-form mb-5">
      <div class="row g-3">
        <div class="col-md-6">
          <label for="account-username" class="form-label">Username</label>
          <input type="text" id="account-username" class="form-control" v-model="username" required>
        </div>
        <div class="col-md-6">
          <label for="account-name" class="form-label">Name</label>
          <input type="text" id="account-name" class="form-control" v-model="name" required>
        </div>
        <div class="col-md-6">
          <label for="account-gender" class="form-label">Gender</label>
          <select id="account-gender" class="form-select" v-model="gender" required>
            <option value="M">M</option>
            <option value="F">F</option>
          </select>
        </div>
        <div class="col-md-6">
          <label for="account-email" class="form-label">Email</label>
          <input type="email" id="account-email" class="form-control" v-model="email" required>
        </div>
        <div class="col-md-6">
          <label for="account-date-of-birth" class="form-label">Date of Birth</label>
          <input type="date" id="account-date-of-birth" class="form-control" v-model="dateOfBirth" required>
        </div>
        <div class="col-md-6">
          <label for="account-role" class="form-label">Role</label>
          <select id="account-role" class="form-select" v-model="role" disabled>
            <option value="ADMIN">ADMIN</option>
            <option value="CUSTOMER">CUSTOMER</option>
          </select>
        </div>
      </div>
      <button type="submit" class="btn btn-success w-100 mt-5">Update Account</button>
    </form>

    <!-- Password Section -->
    <div class="text-center mb-4">
      <h1>Change Password</h1>
    </div>

    <form @submit.prevent="handleChangePassword" class="profile-form">
      <div class="change-password-group">
        <div class="mb-3">
          <label for="account-old-password" class="form-label">Old Password</label>
          <input type="password" id="account-old-password" class="form-control" v-model="oldPassword" required>
        </div>
        <div class="mb-3">
          <label for="account-new-password" class="form-label">New Password</label>
          <input type="password" id="account-new-password" class="form-control" v-model="newPassword" required>
        </div>
        <div>
          <label for="account-new-password-confirmation" class="form-label">Confirm New Password</label>
          <input type="password" id="account-new-password-confirmation" class="form-control" v-model="confirmPassword" required>
        </div>
      </div>
      <button type="submit" class="btn btn-success mt-5 change-password-group">Change Password</button>
    </form>
  </div>
</template>

<style scoped>
.main-content {
  min-height: 100vh;
}

.profile-form {
  border-radius: 10px;
  box-shadow: 0px 4px 10px rgba(0, 0, 0, 0.05);
  width: 80%;
  margin: 0 auto;
  padding-bottom: 50px;
}

h1 {
  font-weight: 700;
}

.btn-success {
  background-color: yellowgreen;
  color: black;
  border: none;
  padding: 10px 0px;
}

.btn-success:hover {
  background-color: rgba(172, 255, 47, 0.529);
}

.change-password-group {
    width: 70%;
    margin: 0 auto;
    display: block;
}

</style>
