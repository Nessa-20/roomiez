# Roomiez frontend — Part 2
Warm pastel brown, cream and sage theme. React, Vite, React Router and Axios only. CSS animations and a CSS apartment illustration; demo avatars use initials because the backend has no photo field. Poppins and Inter load from Google Fonts when online, with local fallbacks.

## Windows CMD
Keep the existing backend running at http://localhost:8080. Extract this folder alongside roomiez-backend. Open a new CMD:

    cd /d "C:\Users\hp\OneDrive\Documents\Roomiez\roomiez-frontend"
    node -v
    npm install
    npm run dev

Open http://localhost:5173. Use that exact origin for backend CORS. If port 5173 is busy, stop the other Vite server first. To build: npm run build.

Demo login: demo1@roomiez.example / Demo@123. Existing database swipes and matches are preserved. To see the match popup, use two compatible demo accounts that have not already swiped each other, and like each other in separate browser sessions. The existing match with demo7 should appear in Matches, not Discover.

## Code
src/api.js: Axios, JWT header and backend error messages.
src/main.jsx: routes, authentication, onboarding, profile editing, Discover, swipe gestures/buttons and Matches. Scores are returned by the backend, never recalculated by React. Contacts are displayed only from /matches. JWT is stored in sessionStorage for the current browser tab; sign out clears it.
src/style.css: responsive theme and animations, reduced-motion support.

No backend changes required. Local demo only. No photo upload, chat, AI or payments. No new database tables. Build and browser testing are pending unless separately reported.

## V3 editorial redesign
Uses the V2 API module and existing endpoint calls. Local original SVG interior artwork is bundled; no photo service is required. Lifestyle choices are buttons with the same values as the original dropdowns. CSS motion respects reduced-motion preferences. Build and live browser regression testing are required locally.
