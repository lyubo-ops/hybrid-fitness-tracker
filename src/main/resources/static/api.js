/**
 * REST API client for Hybrid Fitness Tracker Spring Boot backend.
 * Served from the same origin (http://localhost:8080), so no CORS setup is required.
 */
const Api = (() => {
  const BASE = window.location.protocol === 'file:' ? 'http://localhost:8080/api' : '/api';

  async function request(path, options = {}) {
    const config = {
      headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
      ...options,
    };
    const response = await fetch(`${BASE}${path}`, config);

    if (response.status === 204) {
      return null;
    }

    let payload = null;
    const text = await response.text();
    if (text) {
      try {
        payload = JSON.parse(text);
      } catch {
        payload = { message: text };
      }
    }

    if (!response.ok) {
      const err = new Error(formatApiError(payload, response.status));
      err.status = response.status;
      err.payload = payload;
      throw err;
    }
    return payload;
  }

  function formatApiError(payload, status) {
    if (!payload) return `Request failed with HTTP ${status}`;
    if (payload.fieldErrors && Object.keys(payload.fieldErrors).length > 0) {
      const details = Object.entries(payload.fieldErrors)
        .map(([field, msg]) => `${field}: ${msg}`)
        .join(' | ');
      return `${payload.message || 'Validation failed'} — ${details}`;
    }
    return payload.message || payload.error || `Request failed with HTTP ${status}`;
  }

  function buildQuery(params) {
    const qs = new URLSearchParams();
    Object.entries(params || {}).forEach(([k, v]) => {
      if (v !== null && v !== undefined && v !== '') {
        qs.set(k, String(v));
      }
    });
    const str = qs.toString();
    return str ? `?${str}` : '';
  }

  return {
    // Users
    createUser: (body) => request('/users', { method: 'POST', body: JSON.stringify(body) }),
    getUser: (id) => request(`/users/${id}`),
    updateUser: (id, body) => request(`/users/${id}`, { method: 'PUT', body: JSON.stringify(body) }),

    // Muscle Groups
    getMuscleGroups: () => request('/muscle-groups'),
    createMuscleGroup: (body) => request('/muscle-groups', { method: 'POST', body: JSON.stringify(body) }),
    deleteMuscleGroup: (id) => request(`/muscle-groups/${id}`, { method: 'DELETE' }),

    // Exercises
    getExercises: (filters) => request(`/exercises${buildQuery(filters)}`),
    createExercise: (body) => request('/exercises', { method: 'POST', body: JSON.stringify(body) }),
    updateExercise: (id, body) => request(`/exercises/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
    assignMuscleGroups: (id, muscleGroupIds) =>
      request(`/exercises/${id}/muscle-groups`, {
        method: 'PUT',
        body: JSON.stringify({ muscleGroupIds }),
      }),
    deleteExercise: (id) => request(`/exercises/${id}`, { method: 'DELETE' }),

    // Workouts
    createWorkout: (body) => request('/workouts', { method: 'POST', body: JSON.stringify(body) }),
    getWorkouts: (userId, from, to) => request(`/workouts${buildQuery({ userId, from, to })}`),
    getWorkout: (id) => request(`/workouts/${id}`),
    deleteWorkout: (id) => request(`/workouts/${id}`, { method: 'DELETE' }),
    addStrengthSet: (workoutId, body) =>
      request(`/workouts/${workoutId}/strength-sets`, { method: 'POST', body: JSON.stringify(body) }),
    addCardioLog: (workoutId, body) =>
      request(`/workouts/${workoutId}/cardio-logs`, { method: 'POST', body: JSON.stringify(body) }),

    // Analytics
    getAnalyticsSummary: (userId, from, to) =>
      request(`/analytics/summary${buildQuery({ userId, from, to })}`),
    getMuscleDistribution: (userId, from, to) =>
      request(`/analytics/muscle-groups${buildQuery({ userId, from, to })}`),
    getExerciseProgress: (userId, exerciseId) =>
      request(`/analytics/exercise-progress${buildQuery({ userId, exerciseId })}`),

    // Group Classes & Bookings
    createClass: (body) => request('/classes', { method: 'POST', body: JSON.stringify(body) }),
    getAvailableClasses: () => request('/classes/available'),
    getClass: (classId) => request(`/classes/${classId}`),
    bookClass: (classId, userId) =>
      request(`/classes/${classId}/book`, { method: 'POST', body: JSON.stringify({ userId }) }),
    completeClass: (classId) => request(`/classes/${classId}/complete`, { method: 'POST' }),
    cancelBooking: (bookingId) => request(`/bookings/${bookingId}/cancel`, { method: 'POST' }),
    getUserBookings: (userId) => request(`/users/${userId}/bookings`),

    // Foods & Nutrition
    getFoods: (category) => request(`/foods${buildQuery({ category })}`),
    logFood: (body) => request('/nutrition/entries', { method: 'POST', body: JSON.stringify(body) }),
    deleteFoodEntry: (entryId) => request(`/nutrition/entries/${entryId}`, { method: 'DELETE' }),
    getDailyNutrition: (userId, date) => request(`/nutrition/daily${buildQuery({ userId, date })}`),
  };
})();
