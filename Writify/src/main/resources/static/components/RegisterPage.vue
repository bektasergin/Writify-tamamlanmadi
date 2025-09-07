<template>
  <HeaderComponent />
  <main class="flex-grow-1 d-flex justify-content-center align-items-center">
    <div class="container">
      <div
        class="row justify-content-center align-items-center py-4"
        style="background-color: rgba(41, 128, 185, 0.5); border-radius: 50px"
      >
        <div class="col-md-6 col-lg-5">
          <form @submit.prevent="register">
            <div class="mb-4">
              <label class="form-label" for="user_name">İsim: </label>
              <input
                v-model="user_name"
                type="text"
                id="user_name"
                class="form-control form-control-lg"
                placeholder="İsminizi Giriniz..."
                required
              />
            </div>

            <div class="mb-4">
              <label class="form-label" for="user_surname">Soyisim: </label>
              <input
                v-model="user_surname"
                type="text"
                id="user_surname"
                class="form-control form-control-lg"
                placeholder="Soyisiminizi Giriniz..."
                required
              />
            </div>

            <div class="mb-4">
              <label class="form-label" for="email">Email: </label>
              <input
                v-model="email"
                type="email"
                id="email"
                class="form-control form-control-lg"
                placeholder="Email Giriniz..."
                required
              />
            </div>

            <div class="mb-3">
              <label class="form-label" for="password">Şifre: </label>
              <input
                v-model="password"
                type="password"
                id="password"
                class="form-control form-control-lg"
                placeholder="Şifrenizi Giriniz..."
                required
              />
            </div>

            <div class="d-grid">
              <button type="submit" class="btn btn-primary btn-lg">
                Kayıt Ol
              </button>
            </div>
          </form>

          <div
            v-if="message"
            class="alert mt-3"
            :class="{ 'alert-success': success, 'alert-danger': !success }"
          >
            {{ message }}
          </div>
        </div>
        <div class="col-md-6 col-lg-5">
          <img
            src="https://mdbcdn.b-cdn.net/img/Photos/new-templates/bootstrap-login-form/draw2.webp"
            class="img-fluid mb-4"
            alt="Login Image"
          />
        </div>
      </div>
    </div>
  </main>
  <FooterComponent />
</template>

<script>
import axios from "axios";
import HeaderComponent from "./HeaderComponent.vue";
import FooterComponent from "./FooterComponent.vue";

export default {
  components: {
    HeaderComponent,
    FooterComponent,
  },
  data() {
    return {
      isLoggedIn: false,
      user_name: "",
      user_surname: "",
      email: "",
      password: "",
      message: "",
      success: false,
    };
  },
  methods: {
    checkSessionStatus() {
      axios.get("/session-check").then((response) => {
        this.isLoggedIn = response.data.loggedIn;
        if (response.data.loggedIn) {
          this.user_name = response.data.user_name || "";
          this.user_surname = response.data.user_surname || "";
        } else {
          this.user_name = "";
          this.user_surname = "";
        }
      });
    },
    register() {
      axios
        .post("/addUser", {
          user_name: this.user_name,
          user_surname: this.user_surname,
          email: this.email,
          password: this.password,
        })
        .then((response) => {
          this.success = response.data.success;
          this.message = response.data.message;

          if (this.success) {
            this.$swal.fire({
              title: "Kayıt Başarılı!",
              text: "Giriş sayfasına yönlendiriliyorsunuz...",
              icon: "success",
              timer: 2000,
              showConfirmButton: false,
            });
            setTimeout(() => (window.location.href = "/login-page"), 2000);
          } else {
            this.$swal.fire({
              title: "Kayıt Basarısız!",
              text: this.message,
              icon: "error",
            });
          }
        })
        .catch((error) => {
          this.message = "Sunucu Hatası!";
          this.success = false;
        });
    },
  },
};
</script>
