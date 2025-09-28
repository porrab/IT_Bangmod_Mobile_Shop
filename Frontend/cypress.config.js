// cypress.config.js
import { defineConfig } from 'cypress'

export default defineConfig({
  e2e: {
    specPattern: 'cypress/e2e/**/*.{cy,spec}.{js,jsx,ts,tsx}',
    baseUrl: 'http://intproj24.sit.kmutt.ac.th/us1',
    baseAPI: 'http://intproj24.sit.kmutt.ac.th:8080/us1/itb-mshop',

    // baseUrl: 'http://localhost:5173/us1',
    // baseAPIhttp://localhost:8080/itb-mshop: '',
    experimentalRunAllSpecs: true,
    setupNodeEvents(on, config) {
      return config
    },
  },
})
