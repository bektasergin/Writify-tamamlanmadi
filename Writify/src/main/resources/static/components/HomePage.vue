<template>
  <div class="page-wrapper">
    <HeaderComponent />

    <div
      v-if="isLoggedIn"
      style="display: flex; justify-content: flex-end; margin: 2%"
    >
      <button
        class="btn-metin-ekle"
        @click="openAddModal"
        data-bs-toggle="modal"
        data-bs-target="#metinEkleModal"
      >
        Metin Ekle
      </button>
    </div>

    <!-- Modal -->
    <div
      class="modal fade"
      id="metinEkleModal"
      tabindex="-1"
      aria-labelledby="metinEkleModalLabel"
      aria-hidden="true"
    >
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title" id="metinEkleModalLabel">
              {{ isEditMode ? "Metin Güncelle" : "Metin Ekle" }}
            </h5>
            <button
              type="button"
              class="btn-close"
              data-bs-dismiss="modal"
              aria-label="Close"
            ></button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="isEditMode ? updateForm() : submitForm()">
              <div class="mb-3">
                <label class="form-label">Ad Soyad</label>
                <input
                  type="text"
                  class="form-control"
                  :value="fullName"
                  readonly
                />
              </div>
              <div class="mb-3">
                <label class="form-label">Metin Başlığı</label>
                <input
                  type="text"
                  class="form-control"
                  v-model="metinBaslik"
                  required
                />
              </div>
              <div class="mb-3">
                <label class="form-label">Metin İçeriği</label>
                <textarea
                  class="form-control"
                  v-model="metinIcerik"
                  rows="5"
                  required
                ></textarea>
              </div>
              <button type="submit" class="btn btn-success">
                {{ isEditMode ? "Güncelle" : "Kaydet" }}
              </button>
            </form>
          </div>
        </div>
      </div>
    </div>

    <div class="container-flex my-4">
      <!-- Tüm Metinler Bölümü (Sol Ortalanmış) -->
      <div class="metinler-container">
        <h3>Tüm Metinler</h3>
        <div v-if="texts.length === 0" class="text-muted">Henüz metin yok.</div>
        <div v-for="text in texts" :key="text.textid" class="card custom-card">
          <div class="card-body text-white">
            <div
              style="
                display: flex;
                justify-content: space-between;
                align-items: center;
              "
            >
              <h5 class="card-title mb-1" style="margin-right: auto">
                {{ text.user_name }} {{ text.user_surname }}
              </h5>
              <div
                v-if="isLoggedIn && text.userid === sessionUserId"
                class="dropdown"
                style="margin-left: auto"
              >
                <button
                  class="btn btn-secondary dropdown-toggle"
                  type="button"
                  data-bs-toggle="dropdown"
                  aria-expanded="false"
                >
                  ...
                </button>
                <ul class="dropdown-menu">
                  <li>
                    <a
                      class="dropdown-item"
                      @click="openEditModal(text)"
                      data-bs-toggle="modal"
                      data-bs-target="#metinEkleModal"
                      >Güncelle</a
                    >
                  </li>
                  <li>
                    <a @click="deleteText(text.textid)" class="dropdown-item"
                      >Sil</a
                    >
                  </li>
                </ul>
              </div>
            </div>
            <h6 class="card-subtitle mb-2 text-light">{{ text.text_title }}</h6>
            <p class="card-text" v-html="text.text"></p>
            <div style="display: flex; align-items: center">
              <svg
                xmlns="http://www.w3.org/2000/svg"
                width="20"
                height="20"
                :fill="likes.includes(text.textid) ? 'yellow' : 'white'"
                @click="toggleLike(text)"
                class="bi bi-hand-thumbs-up me-2"
                viewBox="0 0 16 16"
                style="cursor: pointer"
              >
                <path
                  d="M6.956 1.745C7.021.81 7.908.087 8.864.325l.261.066c.463.116.874.456 1.012.965.22.816.533 2.511.062 4.51a10 10 0 0 1 .443-.051c.713-.065 1.669-.072 2.516.21.518.173.994.681 1.2 1.273.184.532.16 1.162-.234 1.733q.086.18.138.363c.077.27.113.567.113.856s-.036.586-.113.856c-.039.135-.09.273-.16.404.169.387.107.819-.003 1.148a3.2 3.2 0 0 1-.488.901c.054.152.076.312.076.465 0 .305-.089.625-.253.912C13.1 15.522 12.437 16 11.5 16H8c-.605 0-1.07-.081-1.466-.218a4.8 4.8 0 0 1-.97-.484l-.048-.03c-.504-.307-.999-.609-2.068-.722C2.682 14.464 2 13.846 2 13V9c0-.85.685-1.432 1.357-1.615.849-.232 1.574-.787 2.132-1.41.56-.627.914-1.28 1.039-1.639.199-.575.356-1.539.428-2.59z"
                />
              </svg>
              <small class="text-light"
                >Beğeni: {{ text.text_like || 0 }}</small
              >
              <svg
                xmlns="http://www.w3.org/2000/svg"
                width="20"
                height="20"
                fill="currentColor"
                class="bi bi-chat-fill ms-3 me-3"
                viewBox="0 0 16 16"
              >
                <path
                  d="M8 15c4.418 0 8-3.134 8-7s-3.582-7-8-7-8 3.134-8 7c0 1.76.743 3.37 1.97 4.6-.097 1.016-.417 2.13-.771 2.966-.079.186.074.394.273.362 2.256-.37 3.597-.938 4.18-1.234A9 9 0 0 0 8 15"
                />
              </svg>
              <svg
                xmlns="http://www.w3.org/2000/svg"
                width="20"
                height="20"
                :fill="favorites.includes(text.textid) ? 'yellow' : 'white'"
                @click="toggleFavorite(text)"
                class="bi bi-hand-thumbs-up"
                viewBox="0 0 16 16"
                style="cursor: pointer"
              >
                <path
                  fill-rule="evenodd"
                  d="M2 15.5V2a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v13.5a.5.5 0 0 1-.74.439L8 13.069l-5.26 2.87A.5.5 0 0 1 2 15.5m6.5-11a.5.5 0 0 0-1 0V6H6a.5.5 0 0 0 0 1h1.5v1.5a.5.5 0 0 0 1 0V7H10a.5.5 0 0 0 0-1H8.5z"
                />
              </svg>
            </div>
          </div>
        </div>
      </div>

      <!-- En Çok Beğenilen Metinler Bölümü (Sağ Ortalanmış) -->
    </div>
    <div class="metinler-container">
      <h3>En Çok Beğenilen Metinler</h3>

      <div v-if="mostFavorited.length === 0" class="text-muted">
        Henüz metin yok.
      </div>

      <div
        v-for="text in mostFavorited"
        :key="text.textid"
        class="card custom-card"
      >
        <div class="card-body text-white">
          <div
            style="
              display: flex;
              justify-content: space-between;
              align-items: center;
            "
          >
            <h5 class="card-title mb-1" style="margin-right: auto">
              {{ text.text_username }} {{ text.text_surname }}
            </h5>

            <!-- Güncelle/Sil işlemleri favorite tablosundan gelmediği için kaldırıldı -->
          </div>

          <h6 class="card-subtitle mb-2 text-light">{{ text.text_title }}</h6>

          <!-- Favorite tablosunda içerik yok, istersen buraya text içeriği için başka sorgu yapmalısın -->
          <!-- <p class="card-text" v-html="text.text"></p> -->

          <div style="display: flex; align-items: center; margin-top: 10px">
            <svg
              xmlns="http://www.w3.org/2000/svg"
              width="20"
              height="20"
              fill="yellow"
              class="bi bi-star me-2"
              viewBox="0 0 16 16"
            >
              <path
                d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.329-.314.158-.888-.283-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.119l-4.898.696c-.441.062-.612.636-.282.95l3.522 3.356-.83 4.73z"
              />
            </svg>
            <small class="text-light">Favori: {{ text.favorite_count }}</small>
          </div>
        </div>
      </div>
    </div>

    <FooterComponent />
  </div>
</template>

<script>
import axios from "axios";
import { Modal } from "bootstrap";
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
      metinBaslik: "",
      metinIcerik: "",
      texts: [],
      mostFavorited: [],
      likes: [],
      favorites: [],
      isEditMode: false,
      editTextId: null,
      sessionUserId: null,
    };
  },
  computed: {
    fullName() {
      return `${this.user_name} ${this.user_surname}`;
    },
  },
  methods: {
    checkSessionStatus() {
      axios.get("/session-check").then((response) => {
        this.isLoggedIn = response.data.loggedIn;
        if (response.data.loggedIn) {
          this.sessionUserId = response.data.userid;
          this.user_name = response.data.user_name || "";
          this.user_surname = response.data.user_surname || "";
          this.loadLikes();
          this.loadFavorites();
        } else {
          this.user_name = "";
          this.user_surname = "";
          this.likes = [];
        }
        this.loadTexts();
        this.loadMostFavorited();
      });
    },
    submitForm() {
      const payload = new URLSearchParams();
      payload.append("text_title", this.metinBaslik);
      payload.append("text", this.metinIcerik);

      axios.post("/addText", payload).then((response) => {
        if (response.data.success) {
          this.$swal.fire({
            title: "Başarılı",
            text: "Metin eklendi.",
            icon: "success",
            confirmButtonText: "Tamam",
          });
        } else {
          this.$swal.fire({
            title: "Hata",
            text: response.data.message,
            icon: "error",
            confirmButtonText: "Tamam",
          });
        }
        this.resetModal();
        this.loadTexts();
        this.loadMostFavorited();
        this.loadLikes();
        this.loadFavorites();
      });
    },
    updateForm() {
      const payload = new URLSearchParams();
      payload.append("textid", this.editTextId);
      payload.append("text_title", this.metinBaslik);
      payload.append("text", this.metinIcerik);

      axios.put("/updateText", payload).then((response) => {
        const swalOptions = {
          confirmButtonText: "Tamam",
        };
        if (response.data.success) {
          Object.assign(swalOptions, {
            title: "Başarılı",
            text: "Metin güncellendi.",
            icon: "success",
          });
          this.resetModal();
          this.loadTexts();
          this.loadMostFavorited();
        } else {
          Object.assign(swalOptions, {
            title: "Hata",
            text: response.data.message,
            icon: "error",
          });
        }
        this.$swal.fire(swalOptions);
      });
    },
    loadTexts() {
      axios.get("/allTexts").then((response) => {
        this.texts = Array.isArray(response.data) ? response.data : [];
      });
    },

    loadMostFavorited() {
      axios.get("/mostFavorited").then((response) => {
        if (response.data.success) {
          this.mostFavorited = response.data.favorites;
        } else {
          console.error("Favori metinler yüklenirken hata oluştu");
        }
      });
    },

    loadLikes() {
      axios.get("/myLikes").then((response) => {
        this.likes =
          response.data.success && Array.isArray(response.data.likes)
            ? response.data.likes
            : [];
      });
    },
    loadFavorites() {
      axios.get("/myFavorites").then((response) => {
        this.favorites =
          response.data.success && Array.isArray(response.data.favorites)
            ? response.data.favorites
            : [];
      });
    },
    toggleLike(text) {
      axios
        .post("/likeToggle", null, { params: { textid: text.textid } })
        .then((response) => {
          if (response.data.success) {
            this.loadLikes();
            this.loadFavorites();
            this.$swal.fire({
              title: "Bilgilendirme",
              text: response.data.liked
                ? "Gönderi Beğenildi."
                : "Gönderi Beğenilenlerden Kaldırıldı!",
              icon: "info",
              confirmButtonText: "Tamam",
            });
          } else {
            this.loadLikes();
            this.loadFavorites();
            this.$swal.fire({
              title: "Bilgilendirme",
              text: response.data.message,
              icon: "info",
              confirmButtonText: "Tamam",
            });
          }
        });
    },
    toggleFavorite(text) {
      axios
        .post(
          "/favoriteToggle",
          {
            textid: text.textid,
            text_title: text.text_title,
            text: text.text,
            text_username: text.user_name,
            text_surname: text.user_surname,
          },
          {
            headers: { "Content-Type": "application/json" },
          }
        )
        .then((response) => {
          if (response.data.success) {
            this.loadLikes();
            this.loadFavorites();
            this.$swal.fire({
              title: "Bilgilendirme",
              text: response.data.favorited
                ? "Gönderi Favorilere Eklendi."
                : "Gönderi Favorilerden Kaldırıldı!",
              icon: "info",
              confirmButtonText: "Tamam",
            });
          } else {
            this.loadLikes();
            this.loadFavorites();
            this.$swal.fire({
              title: "Bilgilendirme",
              text: response.data.message,
              icon: "info",
              confirmButtonText: "Tamam",
            });
          }
        });
    },
    deleteText(textid) {
      axios.delete(`/deleteText?textid=${textid}`).then(() => {
        this.loadTexts();
        this.loadMostFavorited();
        this.loadLikes();
        this.loadFavorites();
        if (response.data.success) {
          this.$swal.fire({
            title: "Bilgilendirme",
            text: "Metin silindi.",
            icon: "info",
            confirmButtonText: "Tamam",
          });
        } else {
          this.$swal.fire({
            title: "Hata",
            text: response.data.message,
            icon: "error",
            confirmButtonText: "Tamam",
          });
        }
      });
    },
    openAddModal() {
      this.isEditMode = false;
      this.metinBaslik = "";
      this.metinIcerik = "";
      this.editTextId = null;
    },
    openEditModal(text) {
      this.isEditMode = true;
      this.metinBaslik = text.text_title;
      this.metinIcerik = text.text;
      this.editTextId = text.textid;
    },
    resetModal() {
      this.metinBaslik = "";
      this.metinIcerik = "";
      this.editTextId = null;
      this.isEditMode = false;
      const modalEl = document.getElementById("metinEkleModal");
      const modalInstance = Modal.getInstance(modalEl);
      if (modalInstance) modalInstance.hide();
    },
  },
  mounted() {
    this.checkSessionStatus();
  },
};
</script>
