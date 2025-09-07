import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";
import path from "path";

export default defineConfig({
  root: "src/main/resources/static",
  plugins: [vue()],
  server: {
    proxy: {
      // Page Route
      "/login-page": "http://localhost:8080",
      "/register-page": "http://localhost:8080",
      //-----------------------------------------

      // API Route
      // AuthController
      "/logout": "http://localhost:8080",
      "/login": "http://localhost:8080",
      "/session-check": "http://localhost:8080",

      // UserController
      "/addUser": "http://localhost:8080",
      "/deleteUser": "http://localhost:8080",
      "/updateUser": "http://localhost:8080",
      "/allUser": "http://localhost:8080",

      // TextController
      "/addText": "http://localhost:8080",
      "/deleteText": "http://localhost:8080",
      "/updateText": "http://localhost:8080",
      "/allTexts": "http://localhost:8080",

      // LikeController
      "/myLikes": "http://localhost:8080",
      "/likeToggle": "http://localhost:8080",

      // FavoriteController
      "/myFavorites": "http://localhost:8080",
      "/favoriteToggle": "http://localhost:8080",
      "/mostFavorited": "http://localhost:8080",
      //-----------------------------------------
    },
  },
  build: {
    outDir: "../../../static-built",
    emptyOutDir: true,
  },
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "src/main/resources/static"),
    },
  },
});
