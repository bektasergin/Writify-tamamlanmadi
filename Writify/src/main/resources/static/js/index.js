import "bootstrap/dist/css/bootstrap.min.css";
import "bootstrap";
import "../css/index.css";
import "../css/header.css";
import "../css/footer.css";

import { createApp } from "vue";
import axios from "axios";
import Swal from "sweetalert2"; 

import HomePage from "../components/HomePage.vue";

const app = createApp(HomePage);

app.config.globalProperties.$axios = axios;
app.config.globalProperties.$swal = Swal;

app.mount("#app");
