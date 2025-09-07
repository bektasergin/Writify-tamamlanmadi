<template>
  <header>
    <nav class="navbar navbar-expand-lg bg-body-tertiary">
      <div
        class="container-fluid d-flex justify-content-between align-items-center"
      >
        <!-- Logo -->
        <a class="navbar-brand d-flex align-items-center me-5" href="/">
          <svg
            width="220"
            height="60"
            viewBox="0 0 220 60"
            xmlns="http://www.w3.org/2000/svg"
          >
            <!-- Sohbet balonu -->
            <path
              class="bubble"
              d="M10 10 h40 a10 10 0 0 1 10 10 v20 a10 10 0 0 1 -10 10 h-30 l-15 10 v-10 h-5 a10 10 0 0 1 -10 -10 v-20 a10 10 0 0 1 10 -10 z"
            />
            <!-- Kalem ucu -->
            <polygon class="pen" points="50,20 60,10 65,15 55,25" />
            <!-- Yazı -->
            <text x="80" y="40" class="text">writify</text>
          </svg>
        </a>

        <!-- Menu Toggle (Mobile) -->
        <button
          class="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#navbarNavAltMarkup"
          aria-controls="navbarNavAltMarkup"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span class="navbar-toggler-icon"></span>
        </button>

        <!-- Menu Items -->
        <div id="app" class="collapse navbar-collapse">
          <div v-if="!isLoggedIn" class="navbar-nav me-auto">
            <a class="nav-link fs-5 me-4" aria-current="page" href="/"
              >Anasayfa</a
            >
            <a class="nav-link fs-5 me-4" href="/hakkimizda">Hakkımızda</a>
            <a class="nav-link fs-5 me-4" href="/iletisim">İletişim</a>
          </div>
          <div v-else class="navbar-nav me-auto">
            <a class="nav-link fs-5 me-4" aria-current="page" href="/"
              >Anasayfa</a
            >
            <a class="nav-link fs-5 me-4" href="/hakkimizda">Hakkımızda</a>
            <a class="nav-link fs-5 me-4" href="/iletisim">İletişim</a>
          </div>

          <!-- Login/Register or User Dropdown -->
          <div class="d-flex align-items-center">
            <div v-if="!isLoggedIn" class="d-flex align-items-center gap-3">
              <a
                @click="login"
                href="/login-page"
                class="btn btn-outline-primary"
                >Giriş Yap</a
              >
              <a
                @click="register"
                href="/register-page"
                class="btn btn-outline-info"
                >Kayıt Ol</a
              >
            </div>
            <div v-else class="d-flex align-items-center gap-3">
              <div class="dropdown">
                <button
                  class="btn btn-outline-secondary dropdown-toggle d-flex align-items-center gap-2"
                  type="button"
                  data-bs-toggle="dropdown"
                  aria-expanded="false"
                  style="
                    border-color: #2980b9;
                    color: #2980b9;
                    background-color: transparent;
                    transition: all 0.3s ease-in-out;
                  "
                >
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    width="16"
                    height="16"
                    fill="currentColor"
                    class="bi bi-person-fill"
                    viewBox="0 0 16 16"
                  >
                    <path
                      d="M3 14s-1 0-1-1 1-4 6-4 6 3 6 4-1 1-1 1zm5-6a3 3 0 1 0 0-6 3 3 0 0 0 0 6"
                    />
                  </svg>
                  {{ user_name }} {{ user_surname }}
                </button>
                <ul class="dropdown-menu dropdown-menu-end">
                  <li><a class="dropdown-item" href="#">Hesabım</a></li>
                  <li>
                    <a class="dropdown-item" href="#">Favoriler</a>
                  </li>
                  <li>
                    <button
                      @click="logout"
                      type="button"
                      class="dropdown-item text-danger"
                    >
                      Çıkış Yap
                    </button>
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </nav>
  </header>
</template>

<script>
import axios from "axios";

export default {
  data() {
    return {
      isLoggedIn: false,
      user_name: "",
      user_surname: "",
    };
  },
  methods: {
    checkSessionStatus() {
      axios
        .get("/session-check")
        .then((res) => {
          this.isLoggedIn = res.data.loggedIn;
          if (this.isLoggedIn) {
            this.user_name = res.data.user_name || "";
            this.user_surname = res.data.user_surname || "";
          } else {
            this.user_name = "";
            this.user_surname = "";
          }
        })
        .catch(() => {
          this.isLoggedIn = false;
          this.user_name = "";
          this.user_surname = "";
        });
    },
    logout() {
      axios
        .post("/logout")
        .then((response) => {
          this.$swal
            .fire({
              title: "Bilgilendirme",
              text: "Çıkış Yapıldı!",
              icon: "info",
              confirmButtonText: "Tamam",
            })
            .then(() => {
              window.location.href = "/";
            });
        })
        .catch(() => {
          this.$swal.fire({
            title: "Bilgilendirme",
            text: "Çıkış Yapılırken bir sıkıntıyla karşılaşıldı!",
            icon: "info",
            confirmButtonText: "Tamam",
          });
        });
    },
    login() {
      window.location.href = "http://localhost:8080/login-page";
    },
    register() {
      window.location.href = "http://localhost:8080/register-page";
    },
  },
  mounted() {
    this.checkSessionStatus();
  },
};
</script>
