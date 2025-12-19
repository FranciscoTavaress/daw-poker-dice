import { defineConfig } from "cypress";

export default defineConfig({
    e2e: {
        baseUrl: "http://nginx",
        specPattern: "cypress/integration/**/*.spec.{js,jsx,ts,tsx}",
        supportFile: false,
    },
});
