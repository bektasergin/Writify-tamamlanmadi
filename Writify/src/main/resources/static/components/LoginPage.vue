<template>
  <div class="d-flex flex-column min-vh-100">
    <HeaderComponent />

    <main class="flex-grow-1 d-flex justify-content-center align-items-center">
      <div class="container">
        <div
          class="row justify-content-center align-items-center"
          style="
            background-color: rgba(41, 128, 185, 0.5);
            border-radius: 30px;
            padding: 2rem;
          "
        >
          <div class="col-md-6 d-none d-md-block">
            <img
              src="https://mdbcdn.b-cdn.net/img/Photos/new-templates/bootstrap-login-form/draw2.webp"
              class="img-fluid"
              alt="Login Image"
            />
          </div>
          <div class="col-md-6 col-lg-5">
            <form @submit.prevent="login">
              <div class="mb-4">
                <label class="form-label" for="email">Email</label>
                <input
                  type="email"
                  id="email"
                  v-model="email"
                  class="form-control form-control-lg"
                  placeholder="Email Giriniz..."
                  required
                />
              </div>

              <div class="mb-3">
                <label class="form-label" for="password">Şifre</label>
                <input
                  type="password"
                  id="password"
                  v-model="password"
                  class="form-control form-control-lg"
                  placeholder="Şifrenizi Giriniz..."
                  required
                />
              </div>

              <div class="d-grid">
                <button type="submit" class="btn btn-primary btn-lg">
                  Giriş
                </button>
              </div>

              <p class="small fw-bold mt-3 mb-0 text-center">
                Hesabınız yok mu?
                <a href="/register-page" class="link-danger">Kayıt Olun</a>
              </p>
            </form>

            <div
              v-if="message"
              class="alert mt-3"
              :class="{ 'alert-success': success, 'alert-danger': !success }"
            >
              {{ message }}
            </div>
          </div>
        </div>
      </div>
    </main>

    <FooterComponent />
  </div>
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
    login() {
      axios
        .post("/login", {
          email: this.email,
          password: this.password,
        })
        .then((response) => {
          this.success = response.data.success;
          this.message = response.data.message; 

          if (this.success) {
            this.$swal
              .fire({
                title: "Giriş Başarılı!",
                text: "Yönlendiriliyorsunuz...",
                icon: "success",
                allowOutsideClick: false,
                allowEscapeKey: false,
                timer: 2000,
                showConfirmButton: false,
              })
              .then(() => {
                window.location.href = "/";
              });
          } else {
            this.$swal.fire({
              title: "Giriş Başarısız!",
              text: this.message || "Email veya şifre hatalı.",
              icon: "error",
            });
          }
        })
        .catch(() => {
          this.$swal.fire({
            title: "Sunucu Hatası!",
            text: "Bir hata oluştu, lütfen daha sonra tekrar deneyiniz.",
            icon: "error",
          });
        });
    },
  },
  mounted() {
    this.checkSessionStatus();
  },
};
</script>
