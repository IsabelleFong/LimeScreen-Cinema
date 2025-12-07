import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap'
import router from './router'
import { createPinia } from 'pinia'

const app = createApp(App);
app.use(createPinia())
app.use(router);  // Use the router
app.mount('#app');
