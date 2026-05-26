/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ['./src/**/*.{html,ts}'],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: '#059669',
          dark:    '#065f46',
          light:   '#d1fae5',
        },
        solar: {
          DEFAULT: '#fbbf24',
          dark:    '#d97706',
        },
        surface: '#f0fdf4',
      },
      fontFamily: {
        sans: ['Inter', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
