/**
 * Hybrid Fitness Tracker — Frontend Application Controller
 */
(() => {
  const STORAGE_KEYS = {
    USERS: 'hft_saved_users_v1',
    ACTIVE_USER_ID: 'hft_active_user_id_v1',
    TRACKED_CLASSES: 'hft_tracked_class_ids_v1',
  };

  const VIEW_META = {
    dashboard: {
      title: 'Dashboard & Analytics',
      subtitle: 'Monitor your strength volume, Zone 2 endurance and training trends.',
    },
    workouts: {
      title: 'Workout Diary',
      subtitle: 'Log hybrid strength sets (1RM & PR detection) and cardio sessions.',
    },
    nutrition: {
      title: 'Nutrition & Macros',
      subtitle: 'Track daily calories, protein, carbs and fat from the seeded food catalog.',
    },
    classes: {
      title: 'Group Classes & Concurrency Booking',
      subtitle: 'Reserve limited spots with pessimistic row locks, 2h cancellation rule and auto-logging.',
    },
    catalog: {
      title: 'Exercise & Muscle Group Catalog',
      subtitle: 'Manage exercises and their Many-to-Many muscle group mappings.',
    },
  };

  const state = {
    activeView: 'dashboard',
    users: [],
    activeUser: null,
    muscleGroups: [],
    exercises: [],
    foods: [],
    workouts: [],
    selectedWorkout: null,
    classes: [],
    bookings: [],
    modalMode: 'create', // 'create' | 'edit'
    charts: { muscle: null, progress: null },
  };

  // ==================== UTILITIES ====================

  const $ = (id) => document.getElementById(id);

  function toIsoDate(date) {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    return `${y}-${m}-${d}`;
  }

  function daysAgo(days) {
    const d = new Date();
    d.setDate(d.getDate() - days);
    return toIsoDate(d);
  }

  function defaultFutureDateTime() {
    const d = new Date();
    d.setDate(d.getDate() + 1);
    d.setHours(18, 0, 0, 0);
    const pad = (n) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }

  function formatDateTime(iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return iso;
    return d.toLocaleString(undefined, {
      year: 'numeric',
      month: 'short',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  function optionalNumber(val) {
    if (val === '' || val === null || val === undefined) return null;
    const n = Number(val);
    return Number.isFinite(n) ? n : null;
  }

  function optionalString(val) {
    const trimmed = (val || '').trim();
    return trimmed.length > 0 ? trimmed : null;
  }

  function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
      .replaceAll('&', '&amp;')
      .replaceAll('<', '&lt;')
      .replaceAll('>', '&gt;')
      .replaceAll('"', '&quot;')
      .replaceAll("'", '&#39;');
  }

  function toast(title, message = '', type = 'info') {
    const el = document.createElement('div');
    el.className = `toast ${type}`;
    el.innerHTML = `
      <div class="toast-title">${escapeHtml(title)}</div>
      ${message ? `<div>${escapeHtml(message)}</div>` : ''}
    `;
    $('toastStack').appendChild(el);
    setTimeout(() => {
      el.style.opacity = '0';
      setTimeout(() => el.remove(), 220);
    }, 4500);
  }

  function getTrackedClassIds() {
    try {
      return JSON.parse(localStorage.getItem(STORAGE_KEYS.TRACKED_CLASSES) || '[]');
    } catch {
      return [];
    }
  }

  function rememberClassId(id) {
    const set = new Set(getTrackedClassIds());
    set.add(Number(id));
    localStorage.setItem(STORAGE_KEYS.TRACKED_CLASSES, JSON.stringify([...set]));
  }

  function saveUsersToStorage() {
    localStorage.setItem(STORAGE_KEYS.USERS, JSON.stringify(state.users));
    if (state.activeUser) {
      localStorage.setItem(STORAGE_KEYS.ACTIVE_USER_ID, String(state.activeUser.id));
    } else {
      localStorage.removeItem(STORAGE_KEYS.ACTIVE_USER_ID);
    }
  }

  // ==================== INITIALIZATION ====================

  document.addEventListener('DOMContentLoaded', async () => {
    initDateInputs();
    bindEvents();
    await checkBackendAndBootstrap();
  });

  function initDateInputs() {
    const today = toIsoDate(new Date());
    const thirtyDaysAgo = daysAgo(30);

    $('analyticsFrom').value = thirtyDaysAgo;
    $('analyticsTo').value = today;
    $('workoutsFrom').value = thirtyDaysAgo;
    $('workoutsTo').value = today;

    $('workoutDateInput').value = today;
    $('workoutDateInput').max = today;

    $('nutritionDate').value = today;
    $('nutritionDate').max = today;

    $('classStartTimeInput').value = defaultFutureDateTime();
  }

  async function checkBackendAndBootstrap() {
    const statusEl = $('apiStatus');
    try {
      await loadReferenceData();
      statusEl.classList.add('online');
      statusEl.querySelector('span:last-child').textContent = 'API Connected';
      await restoreSavedUsers();
      renderUserControls();
      await refreshActiveView();
    } catch (err) {
      statusEl.classList.add('offline');
      statusEl.querySelector('span:last-child').textContent = 'API Offline';
      toast('Backend unreachable', 'Start Spring Boot on port 8080 and refresh.', 'error');
    }
  }

  async function loadReferenceData() {
    const [muscleGroups, exercises, foods] = await Promise.all([
      Api.getMuscleGroups(),
      Api.getExercises(),
      Api.getFoods(),
    ]);
    state.muscleGroups = muscleGroups;
    state.exercises = exercises;
    state.foods = foods;
    populateReferenceSelects();
  }

  async function restoreSavedUsers() {
    let saved = [];
    try {
      saved = JSON.parse(localStorage.getItem(STORAGE_KEYS.USERS) || '[]');
    } catch {
      saved = [];
    }

    // Verify saved users still exist in current database (important when restarting H2)
    const verified = [];
    for (const u of saved) {
      try {
        const fresh = await Api.getUser(u.id);
        verified.push(fresh);
      } catch {
        // Ignore stale user IDs from previous H2 runs
      }
    }

    // If none found, also check if User #1 exists in DB
    if (verified.length === 0) {
      try {
        const first = await Api.getUser(1);
        verified.push(first);
      } catch {
        // Fresh database with no users yet
      }
    }

    state.users = verified;
    const savedActiveId = Number(localStorage.getItem(STORAGE_KEYS.ACTIVE_USER_ID));
    state.activeUser = verified.find((u) => u.id === savedActiveId) || verified[0] || null;
    saveUsersToStorage();
  }

  function populateReferenceSelects() {
    // Exercise dropdowns
    const exerciseOpts = state.exercises
      .map((ex) => `<option value="${ex.id}">${escapeHtml(ex.name)} (${ex.equipment})</option>`)
      .join('');
    $('setExerciseSelect').innerHTML = exerciseOpts || '<option value="">No exercises</option>';
    $('progressExerciseSelect').innerHTML = exerciseOpts || '<option value="">No exercises</option>';

    // Muscle group filter + checkboxes
    $('filterMuscleGroup').innerHTML =
      '<option value="">All Muscles</option>' +
      state.muscleGroups.map((m) => `<option value="${m.id}">${escapeHtml(m.name)}</option>`).join('');

    $('exerciseMuscleCheckboxes').innerHTML = state.muscleGroups
      .map(
        (m) => `
        <label class="pill-check">
          <input type="checkbox" name="muscleGroupIds" value="${m.id}" />
          <span>${escapeHtml(m.name)}</span>
        </label>`
      )
      .join('');

    populateFoodSelect(state.foods);
  }

  function populateFoodSelect(foods) {
    $('foodSelect').innerHTML = foods
      .map(
        (f) =>
          `<option value="${f.id}">${escapeHtml(f.name)} — ${f.caloriesPer100g} kcal (P:${f.proteinPer100g} C:${f.carbsPer100g} F:${f.fatPer100g})</option>`
      )
      .join('');
    updateFoodMacroPreview();
  }

  // ==================== NAVIGATION & EVENTS ====================

  function bindEvents() {
    // Sidebar navigation
    $('navMenu').addEventListener('click', (e) => {
      const btn = e.target.closest('.nav-item');
      if (!btn) return;
      switchView(btn.dataset.view);
    });

    document.querySelectorAll('[data-goto]').forEach((btn) => {
      btn.addEventListener('click', () => switchView(btn.dataset.goto));
    });

    // User bar & modal
    $('userSelect').addEventListener('change', async (e) => {
      const id = Number(e.target.value);
      state.activeUser = state.users.find((u) => u.id === id) || null;
      state.selectedWorkout = null;
      saveUsersToStorage();
      renderUserControls();
      await refreshActiveView();
    });

    $('btnNewProfile').addEventListener('click', () => openUserModal('create', 'create'));
    $('btnOpenLoadUser').addEventListener('click', () => openUserModal('create', 'load'));
    $('btnEditProfile').addEventListener('click', () => {
      if (!state.activeUser) return openUserModal('create', 'create');
      openUserModal('edit', 'create');
    });
    $('btnQuickDemoUser').addEventListener('click', createDemoUser);

    $('closeUserModal').addEventListener('click', closeUserModal);
    $('cancelUserModal').addEventListener('click', closeUserModal);
    $('cancelLoadUserModal').addEventListener('click', closeUserModal);

    $('userModalTabs').addEventListener('click', (e) => {
      const btn = e.target.closest('.tab-btn');
      if (!btn) return;
      setUserModalTab(btn.dataset.tab);
    });

    $('userForm').addEventListener('submit', handleUserFormSubmit);
    $('loadUserByIdForm').addEventListener('submit', handleLoadUserById);

    // Dashboard controls
    $('btnRefreshAnalytics').addEventListener('click', loadDashboardView);
    $('progressExerciseSelect').addEventListener('change', loadExerciseProgressChart);
    document.querySelectorAll('.preset-range').forEach((btn) => {
      btn.addEventListener('click', () => {
        const days = Number(btn.dataset.days);
        $('analyticsFrom').value = daysAgo(days);
        $('analyticsTo').value = toIsoDate(new Date());
        loadDashboardView();
      });
    });

    // Workouts
    $('createWorkoutForm').addEventListener('submit', handleCreateWorkout);
    $('btnFilterWorkouts').addEventListener('click', loadWorkoutsView);
    $('btnDeleteWorkout').addEventListener('click', handleDeleteWorkout);
    $('addStrengthSetForm').addEventListener('submit', handleAddStrengthSet);
    $('addCardioLogForm').addEventListener('submit', handleAddCardioLog);

    // Nutrition
    $('btnRefreshNutrition').addEventListener('click', loadNutritionView);
    $('foodCategoryFilter').addEventListener('change', handleFoodCategoryFilter);
    $('foodSelect').addEventListener('change', updateFoodMacroPreview);
    $('foodGramsInput').addEventListener('input', updateFoodMacroPreview);
    $('logFoodForm').addEventListener('submit', handleLogFood);

    // Classes
    $('createClassForm').addEventListener('submit', handleCreateClass);
    $('btnRefreshClasses').addEventListener('click', loadClassesView);

    // Catalog
    $('filterEquipment').addEventListener('change', loadCatalogView);
    $('filterMuscleGroup').addEventListener('change', loadCatalogView);
    $('createExerciseForm').addEventListener('submit', handleCreateExercise);
    $('createMuscleGroupForm').addEventListener('submit', handleCreateMuscleGroup);
  }

  async function switchView(viewName) {
    state.activeView = viewName;
    document.querySelectorAll('.nav-item').forEach((el) => {
      el.classList.toggle('active', el.dataset.view === viewName);
    });
    document.querySelectorAll('.view').forEach((el) => {
      el.classList.toggle('active', el.id === `view-${viewName}`);
    });
    const meta = VIEW_META[viewName];
    if (meta) {
      $('pageTitle').textContent = meta.title;
      $('pageSubtitle').textContent = meta.subtitle;
    }
    await refreshActiveView();
  }

  async function refreshActiveView() {
    switch (state.activeView) {
      case 'dashboard':
        await loadDashboardView();
        break;
      case 'workouts':
        await loadWorkoutsView();
        break;
      case 'nutrition':
        await loadNutritionView();
        break;
      case 'classes':
        await loadClassesView();
        break;
      case 'catalog':
        await loadCatalogView();
        break;
    }
  }

  // ==================== USER MANAGEMENT ====================

  function renderUserControls() {
    const select = $('userSelect');
    const banner = $('onboardingBanner');
    const editBtn = $('btnEditProfile');

    if (state.users.length === 0) {
      select.innerHTML = '<option value="">No active user</option>';
      banner.classList.remove('hidden');
      editBtn.disabled = true;
    } else {
      select.innerHTML = state.users
        .map(
          (u) =>
            `<option value="${u.id}" ${state.activeUser?.id === u.id ? 'selected' : ''}>#${u.id} ${escapeHtml(u.username)}</option>`
        )
        .join('');
      banner.classList.add('hidden');
      editBtn.disabled = false;
    }
    renderHeartRateZones();
  }

  function renderHeartRateZones() {
    const maxHr = state.activeUser?.maxHeartRate;
    $('hrMaxBadge').textContent = maxHr ? `Max HR: ${maxHr} bpm` : 'Max HR: not set';
    const container = $('hrZonesList');

    if (!maxHr) {
      container.innerHTML =
        '<div class="empty-state">Set Max Heart Rate in your profile to calculate Zone 1–5 ranges automatically.</div>';
      return;
    }

    const zones = [
      { z: 1, name: 'Zone 1 — Recovery', min: 0, max: Math.round(maxHr * 0.59), pct: '< 60%' },
      { z: 2, name: 'Zone 2 — Endurance', min: Math.round(maxHr * 0.6), max: Math.round(maxHr * 0.69), pct: '60–69%' },
      { z: 3, name: 'Zone 3 — Aerobic', min: Math.round(maxHr * 0.7), max: Math.round(maxHr * 0.79), pct: '70–79%' },
      { z: 4, name: 'Zone 4 — Threshold', min: Math.round(maxHr * 0.8), max: Math.round(maxHr * 0.89), pct: '80–89%' },
      { z: 5, name: 'Zone 5 — Max Effort', min: Math.round(maxHr * 0.9), max: maxHr, pct: '90–100%' },
    ];

    container.innerHTML = zones
      .map(
        (item) => `
        <div class="hr-zone-row ${item.z === 2 ? 'zone-2' : ''}">
          <span><strong>${item.name}</strong> <span class="muted">(${item.pct})</span></span>
          <span>${item.z === 1 ? `< ${item.max + 1}` : `${item.min}–${item.max}`} bpm</span>
        </div>`
      )
      .join('');
  }

  function openUserModal(mode, tab = 'create') {
    state.modalMode = mode;
    const form = $('userForm');
    form.reset();

    if (mode === 'edit' && state.activeUser) {
      $('userModalTitle').textContent = `Edit Profile — ${state.activeUser.username}`;
      $('userModalTabs').classList.add('hidden');
      $('usernameFieldWrap').classList.add('hidden');
      $('emailFieldWrap').classList.add('hidden');
      form.username.required = false;
      form.email.required = false;
      form.bodyWeightKg.value = state.activeUser.bodyWeightKg ?? '';
      form.maxHeartRate.value = state.activeUser.maxHeartRate ?? '';
      $('userFormSubmitBtn').textContent = 'Update Profile';
      setUserModalTab('create');
    } else {
      $('userModalTitle').textContent = 'User Profile';
      $('userModalTabs').classList.remove('hidden');
      $('usernameFieldWrap').classList.remove('hidden');
      $('emailFieldWrap').classList.remove('hidden');
      form.username.required = true;
      form.email.required = true;
      $('userFormSubmitBtn').textContent = 'Create User';
      setUserModalTab(tab);
    }

    $('userModal').classList.remove('hidden');
  }

  function setUserModalTab(tab) {
    document.querySelectorAll('#userModalTabs .tab-btn').forEach((b) => {
      b.classList.toggle('active', b.dataset.tab === tab);
    });
    $('userForm').classList.toggle('hidden', tab !== 'create');
    $('loadUserByIdForm').classList.toggle('hidden', tab !== 'load');
  }

  function closeUserModal() {
    $('userModal').classList.add('hidden');
  }

  async function handleUserFormSubmit(e) {
    e.preventDefault();
    const form = e.target;
    try {
      let user;
      if (state.modalMode === 'edit' && state.activeUser) {
        user = await Api.updateUser(state.activeUser.id, {
          bodyWeightKg: optionalNumber(form.bodyWeightKg.value),
          maxHeartRate: optionalNumber(form.maxHeartRate.value),
        });
        state.users = state.users.map((u) => (u.id === user.id ? user : u));
        toast('Profile updated', `${user.username} saved.`, 'success');
      } else {
        user = await Api.createUser({
          username: form.username.value.trim(),
          email: form.email.value.trim(),
          bodyWeightKg: optionalNumber(form.bodyWeightKg.value),
          maxHeartRate: optionalNumber(form.maxHeartRate.value),
        });
        state.users.push(user);
        toast('User created', `Switched to ${user.username} (#${user.id}).`, 'success');
      }
      state.activeUser = user;
      saveUsersToStorage();
      renderUserControls();
      closeUserModal();
      await refreshActiveView();
    } catch (err) {
      toast('Could not save profile', err.message, 'error');
    }
  }

  async function handleLoadUserById(e) {
    e.preventDefault();
    const id = Number(e.target.userId.value);
    try {
      const user = await Api.getUser(id);
      if (!state.users.some((u) => u.id === user.id)) {
        state.users.push(user);
      }
      state.activeUser = user;
      saveUsersToStorage();
      renderUserControls();
      closeUserModal();
      toast('Profile loaded', `Active user: ${user.username} (#${user.id})`, 'success');
      await refreshActiveView();
    } catch (err) {
      toast('User not found', err.message, 'error');
    }
  }

  async function createDemoUser() {
    const suffix = Math.floor(100 + Math.random() * 900);
    try {
      const user = await Api.createUser({
        username: `athlete_${suffix}`,
        email: `athlete_${suffix}@hybridfit.local`,
        bodyWeightKg: 78.0,
        maxHeartRate: 200,
      });
      state.users.push(user);
      state.activeUser = user;
      saveUsersToStorage();
      renderUserControls();
      toast('Demo profile ready', `Created ${user.username} (Max HR: 200 bpm).`, 'success');
      await refreshActiveView();
    } catch (err) {
      toast('Demo user failed', err.message, 'error');
    }
  }

  function requireActiveUser() {
    if (!state.activeUser) {
      toast('No active user', 'Create or load a user profile first.', 'error');
      openUserModal('create', 'create');
      return false;
    }
    return true;
  }

  // ==================== DASHBOARD & ANALYTICS ====================

  async function loadDashboardView() {
    renderHeartRateZones();
    if (!state.activeUser) {
      $('kpiWorkouts').textContent = '0';
      $('kpiVolume').textContent = '0';
      $('kpiCardio').textContent = '0';
      $('kpiZone2').textContent = '0';
      return;
    }

    const userId = state.activeUser.id;
    const from = $('analyticsFrom').value;
    const to = $('analyticsTo').value;
    $('kpiRangeLabel').textContent = `${from} → ${to}`;

    try {
      const [summary, muscles, nutrition] = await Promise.all([
        Api.getAnalyticsSummary(userId, from, to),
        Api.getMuscleDistribution(userId, from, to),
        Api.getDailyNutrition(userId, toIsoDate(new Date())),
      ]);

      $('kpiWorkouts').textContent = summary.totalWorkouts;
      $('kpiVolume').textContent = Number(summary.totalStrengthVolumeKg).toLocaleString();
      $('kpiCardio').textContent = summary.totalCardioMinutes;
      $('kpiZone2').textContent = summary.zone2Minutes;

      $('dashCal').textContent = `${Math.round(nutrition.totals.calories)} kcal`;
      $('dashPro').textContent = `${nutrition.totals.proteinG} g`;
      $('dashCarb').textContent = `${nutrition.totals.carbsG} g`;
      $('dashFat').textContent = `${nutrition.totals.fatG} g`;

      renderMuscleChart(muscles);
      await loadExerciseProgressChart();
    } catch (err) {
      toast('Analytics error', err.message, 'error');
    }
  }

  function renderMuscleChart(items) {
    const emptyEl = $('muscleChartEmpty');
    const canvas = $('muscleChart');
    if (state.charts.muscle) {
      state.charts.muscle.destroy();
      state.charts.muscle = null;
    }

    if (!items || items.length === 0) {
      emptyEl.classList.remove('hidden');
      canvas.classList.add('hidden');
      return;
    }

    emptyEl.classList.add('hidden');
    canvas.classList.remove('hidden');

    if (typeof Chart === 'undefined') return;
    state.charts.muscle = new Chart(canvas, {
      type: 'bar',
      data: {
        labels: items.map((i) => i.muscleGroup),
        datasets: [
          {
            label: 'Strength Sets',
            data: items.map((i) => i.setCount),
            backgroundColor: '#14b8a6',
            borderRadius: 6,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: {
          x: { ticks: { color: '#94a3b8' }, grid: { display: false } },
          y: { beginAtZero: true, ticks: { color: '#94a3b8', precision: 0 }, grid: { color: '#243047' } },
        },
      },
    });
  }

  async function loadExerciseProgressChart() {
    const emptyEl = $('progressChartEmpty');
    const canvas = $('progressChart');
    if (state.charts.progress) {
      state.charts.progress.destroy();
      state.charts.progress = null;
    }

    const exerciseId = Number($('progressExerciseSelect').value);
    if (!state.activeUser || !exerciseId) {
      emptyEl.classList.remove('hidden');
      canvas.classList.add('hidden');
      return;
    }

    try {
      const points = await Api.getExerciseProgress(state.activeUser.id, exerciseId);
      if (!points || points.length === 0) {
        emptyEl.classList.remove('hidden');
        canvas.classList.add('hidden');
        return;
      }
      emptyEl.classList.add('hidden');
      canvas.classList.remove('hidden');

      if (typeof Chart === 'undefined') return;
      state.charts.progress = new Chart(canvas, {
        type: 'line',
        data: {
          labels: points.map((p) => p.date),
          datasets: [
            {
              label: 'Max Weight (kg)',
              data: points.map((p) => p.maxWeightKg),
              borderColor: '#f59e0b',
              backgroundColor: 'rgba(245, 158, 11, 0.15)',
              tension: 0.3,
              fill: true,
              yAxisID: 'y',
            },
            {
              label: 'Total Volume (kg)',
              data: points.map((p) => p.totalVolumeKg),
              borderColor: '#38bdf8',
              tension: 0.3,
              yAxisID: 'y1',
            },
          ],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: { legend: { labels: { color: '#cbd5e1' } } },
          scales: {
            x: { ticks: { color: '#94a3b8' }, grid: { display: false } },
            y: {
              position: 'left',
              ticks: { color: '#f59e0b' },
              grid: { color: '#243047' },
              title: { display: true, text: 'Max kg', color: '#f59e0b' },
            },
            y1: {
              position: 'right',
              ticks: { color: '#38bdf8' },
              grid: { drawOnChartArea: false },
              title: { display: true, text: 'Volume kg', color: '#38bdf8' },
            },
          },
        },
      });
    } catch (err) {
      toast('Progress chart error', err.message, 'error');
    }
  }

  // ==================== WORKOUTS ====================

  async function loadWorkoutsView() {
    if (!state.activeUser) {
      $('workoutSessionList').innerHTML = '<div class="empty-state">Create or select a user first.</div>';
      renderSelectedWorkout(null);
      return;
    }

    const from = $('workoutsFrom').value;
    const to = $('workoutsTo').value;
    try {
      state.workouts = await Api.getWorkouts(state.activeUser.id, from, to);
      renderWorkoutList();

      if (state.selectedWorkout) {
        const stillExists = state.workouts.find((w) => w.id === state.selectedWorkout.id);
        if (stillExists) {
          await selectWorkout(stillExists.id);
        } else {
          renderSelectedWorkout(null);
        }
      } else if (state.workouts.length > 0) {
        await selectWorkout(state.workouts[0].id);
      } else {
        renderSelectedWorkout(null);
      }
    } catch (err) {
      toast('Failed to load workouts', err.message, 'error');
    }
  }

  function renderWorkoutList() {
    const listEl = $('workoutSessionList');
    if (state.workouts.length === 0) {
      listEl.innerHTML = '<div class="empty-state">No workout sessions in this date range.</div>';
      return;
    }

    listEl.innerHTML = state.workouts
      .map(
        (w) => `
        <div class="session-item ${state.selectedWorkout?.id === w.id ? 'active' : ''}" data-workout-id="${w.id}">
          <div class="session-item-top">
            <span>${escapeHtml(w.title)}</span>
            <span class="badge badge-muted">${w.date}</span>
          </div>
          <div class="session-item-meta">
            <span>Vol: ${w.totalVolumeKg} kg</span>
            <span>Sets: ${w.strengthSets.length}</span>
            <span>Cardio: ${w.cardioLogs.length}</span>
          </div>
        </div>`
      )
      .join('');

    listEl.querySelectorAll('.session-item').forEach((el) => {
      el.addEventListener('click', () => selectWorkout(Number(el.dataset.workoutId)));
    });
  }

  async function selectWorkout(workoutId) {
    try {
      const detail = await Api.getWorkout(workoutId);
      renderSelectedWorkout(detail);
      renderWorkoutList();
    } catch (err) {
      toast('Error loading workout', err.message, 'error');
    }
  }

  function renderSelectedWorkout(workout) {
    state.selectedWorkout = workout;
    if (!workout) {
      $('workoutDetailEmpty').classList.remove('hidden');
      $('workoutDetailPanel').classList.add('hidden');
      return;
    }

    $('workoutDetailEmpty').classList.add('hidden');
    $('workoutDetailPanel').classList.remove('hidden');

    $('detailTitle').textContent = workout.title;
    $('detailMeta').textContent = `${workout.date}${workout.totalDurationMinutes ? ` · ${workout.totalDurationMinutes} min` : ''} · Total Volume: ${workout.totalVolumeKg} kg`;

    const notesEl = $('detailNotes');
    if (workout.notes) {
      notesEl.textContent = workout.notes;
      notesEl.classList.remove('hidden');
    } else {
      notesEl.classList.add('hidden');
    }

    const volEntries = Object.entries(workout.volumeByExercise || {});
    $('detailVolumeStrip').innerHTML =
      volEntries.length > 0
        ? volEntries
            .map(([name, vol]) => `<span class="badge badge-teal">${escapeHtml(name)}: ${vol} kg</span>`)
            .join('')
        : '<span class="muted">Add strength sets below to calculate tonnage per exercise.</span>';

    // Auto-increment next set number hint
    $('setNumberInput').value = (workout.strengthSets?.length || 0) + 1;

    // Strength sets table
    const setsBody = $('strengthSetsBody');
    if (!workout.strengthSets || workout.strengthSets.length === 0) {
      setsBody.innerHTML = '<tr><td colspan="7" class="empty-state">No strength sets logged yet.</td></tr>';
    } else {
      setsBody.innerHTML = workout.strengthSets
        .map(
          (s) => `
          <tr>
            <td><strong>${escapeHtml(s.exerciseName)}</strong></td>
            <td>#${s.setNumber}</td>
            <td>${s.reps} × ${s.weightKg} kg</td>
            <td>${s.rpe ?? '—'}</td>
            <td>${s.volumeKg} kg</td>
            <td>${s.estimatedOneRepMax} kg</td>
            <td>${s.isPersonalRecord ? '<span class="badge badge-gold">★ NEW PR</span>' : '<span class="muted">—</span>'}</td>
          </tr>`
        )
        .join('');
    }

    // Cardio logs table
    const cardioBody = $('cardioLogsBody');
    if (!workout.cardioLogs || workout.cardioLogs.length === 0) {
      cardioBody.innerHTML = '<tr><td colspan="7" class="empty-state">No cardio logs yet.</td></tr>';
    } else {
      cardioBody.innerHTML = workout.cardioLogs
        .map(
          (c) => `
          <tr>
            <td><strong>${c.type}</strong></td>
            <td>${c.durationMinutes} min</td>
            <td>${c.distanceKm != null ? `${c.distanceKm} km` : '—'}</td>
            <td>${c.avgSpeedKmh != null ? `${c.avgSpeedKmh} km/h` : '—'}${c.paceMinPerKm != null ? ` (${c.paceMinPerKm} min/km)` : ''}</td>
            <td>${c.inclinePercent != null ? `${c.inclinePercent}%` : '—'}</td>
            <td>${c.avgHeartRate != null ? `${c.avgHeartRate} bpm` : '—'}</td>
            <td>${c.heartRateZone != null ? `<span class="badge ${c.heartRateZone === 2 ? 'badge-teal' : 'badge-blue'}">Zone ${c.heartRateZone}</span>` : '—'}</td>
          </tr>`
        )
        .join('');
    }
  }

  async function handleCreateWorkout(e) {
    e.preventDefault();
    if (!requireActiveUser()) return;
    const f = e.target;
    try {
      const created = await Api.createWorkout({
        userId: state.activeUser.id,
        date: f.date.value,
        title: f.title.value.trim(),
        notes: optionalString(f.notes.value),
        totalDurationMinutes: optionalNumber(f.totalDurationMinutes.value),
      });
      f.reset();
      $('workoutDateInput').value = toIsoDate(new Date());
      state.selectedWorkout = created;
      toast('Workout started', created.title, 'success');
      await loadWorkoutsView();
      await selectWorkout(created.id);
    } catch (err) {
      toast('Could not create workout', err.message, 'error');
    }
  }

  async function handleDeleteWorkout() {
    if (!state.selectedWorkout) return;
    if (!confirm(`Delete "${state.selectedWorkout.title}" and all its sets/cardio logs?`)) return;
    try {
      await Api.deleteWorkout(state.selectedWorkout.id);
      toast('Workout deleted', state.selectedWorkout.title, 'info');
      state.selectedWorkout = null;
      await loadWorkoutsView();
    } catch (err) {
      toast('Delete failed', err.message, 'error');
    }
  }

  async function handleAddStrengthSet(e) {
    e.preventDefault();
    if (!state.selectedWorkout) return;
    const f = e.target;
    try {
      const res = await Api.addStrengthSet(state.selectedWorkout.id, {
        exerciseId: Number(f.exerciseId.value),
        setNumber: Number(f.setNumber.value),
        reps: Number(f.reps.value),
        weightKg: Number(f.weightKg.value),
        rpe: optionalNumber(f.rpe.value),
      });
      if (res.isPersonalRecord) {
        toast('New Personal Record!', `${res.exerciseName}: ${res.weightKg} kg × ${res.reps} (Est. 1RM: ${res.estimatedOneRepMax} kg)`, 'pr');
      } else {
        toast('Set logged', `Volume: ${res.volumeKg} kg · Est. 1RM: ${res.estimatedOneRepMax} kg`, 'success');
      }
      await loadWorkoutsView();
      await selectWorkout(state.selectedWorkout.id);
    } catch (err) {
      toast('Could not add set', err.message, 'error');
    }
  }

  async function handleAddCardioLog(e) {
    e.preventDefault();
    if (!state.selectedWorkout) return;
    const f = e.target;
    try {
      const res = await Api.addCardioLog(state.selectedWorkout.id, {
        type: f.type.value,
        durationMinutes: Number(f.durationMinutes.value),
        distanceKm: optionalNumber(f.distanceKm.value),
        avgSpeedKmh: optionalNumber(f.avgSpeedKmh.value),
        inclinePercent: optionalNumber(f.inclinePercent.value),
        avgHeartRate: optionalNumber(f.avgHeartRate.value),
        heartRateZone: optionalNumber(f.heartRateZone.value),
      });
      f.reset();
      toast(
        'Cardio logged',
        `${res.type} · ${res.durationMinutes} min${res.heartRateZone ? ` · Zone ${res.heartRateZone}` : ''}`,
        'success'
      );
      await loadWorkoutsView();
      await selectWorkout(state.selectedWorkout.id);
    } catch (err) {
      toast('Could not log cardio', err.message, 'error');
    }
  }

  // ==================== NUTRITION ====================

  async function loadNutritionView() {
    if (!state.activeUser) {
      $('nutritionEntriesBody').innerHTML = '<tr><td colspan="6" class="empty-state">Select a user profile first.</td></tr>';
      return;
    }
    const date = $('nutritionDate').value || toIsoDate(new Date());
    try {
      const daily = await Api.getDailyNutrition(state.activeUser.id, date);
      const t = daily.totals;
      $('nutCal').textContent = Math.round(t.calories);
      $('nutPro').textContent = t.proteinG;
      $('nutCarb').textContent = t.carbsG;
      $('nutFat').textContent = t.fatG;
      $('nutritionEntryCount').textContent = `${daily.entries.length} entries`;

      // Macro split bar (by kcal contribution: P*4, C*4, F*9)
      const pCal = t.proteinG * 4;
      const cCal = t.carbsG * 4;
      const fCal = t.fatG * 9;
      const totalCal = pCal + cCal + fCal;
      const bar = $('macroSplitBar');
      if (totalCal > 0) {
        bar.innerHTML = `
          <div class="macro-seg-protein" style="width:${(pCal / totalCal) * 100}%"></div>
          <div class="macro-seg-carbs" style="width:${(cCal / totalCal) * 100}%"></div>
          <div class="macro-seg-fat" style="width:${(fCal / totalCal) * 100}%"></div>
        `;
      } else {
        bar.innerHTML = '';
      }

      const body = $('nutritionEntriesBody');
      if (daily.entries.length === 0) {
        body.innerHTML = '<tr><td colspan="6" class="empty-state">No food logged for this date.</td></tr>';
      } else {
        body.innerHTML = daily.entries
          .map(
            (e) => `
            <tr>
              <td><span class="badge badge-muted">${e.mealType}</span></td>
              <td><strong>${escapeHtml(e.foodName)}</strong></td>
              <td>${e.grams} g</td>
              <td>${Math.round(e.calories)}</td>
              <td>${e.proteinG}g / ${e.carbsG}g / ${e.fatG}g</td>
              <td><button class="btn btn-danger btn-sm" data-del-food="${e.id}">✕</button></td>
            </tr>`
          )
          .join('');
        body.querySelectorAll('[data-del-food]').forEach((btn) => {
          btn.addEventListener('click', () => handleDeleteFoodEntry(Number(btn.dataset.delFood)));
        });
      }
    } catch (err) {
      toast('Nutrition error', err.message, 'error');
    }
  }

  async function handleFoodCategoryFilter() {
    const category = $('foodCategoryFilter').value;
    try {
      const foods = await Api.getFoods(category);
      populateFoodSelect(foods);
    } catch (err) {
      toast('Could not filter foods', err.message, 'error');
    }
  }

  function updateFoodMacroPreview() {
    const foodId = Number($('foodSelect').value);
    const grams = Number($('foodGramsInput').value) || 0;
    const food = state.foods.find((f) => f.id === foodId);
    if (!food || grams <= 0) {
      $('foodMacroPreview').textContent = 'Select a food and grams to preview macros.';
      return;
    }
    const factor = grams / 100;
    const cal = Math.round(food.caloriesPer100g * factor);
    const pro = (food.proteinPer100g * factor).toFixed(1);
    const carb = (food.carbsPer100g * factor).toFixed(1);
    const fat = (food.fatPer100g * factor).toFixed(1);
    $('foodMacroPreview').innerHTML = `<strong>${grams}g ${escapeHtml(food.name)}:</strong> ${cal} kcal · Protein ${pro}g · Carbs ${carb}g · Fat ${fat}g`;
  }

  async function handleLogFood(e) {
    e.preventDefault();
    if (!requireActiveUser()) return;
    const f = e.target;
    try {
      const entry = await Api.logFood({
        userId: state.activeUser.id,
        foodId: Number(f.foodId.value),
        grams: Number(f.grams.value),
        mealType: f.mealType.value,
        date: $('nutritionDate').value || toIsoDate(new Date()),
      });
      toast('Food logged', `${entry.grams}g ${entry.foodName} (+${Math.round(entry.calories)} kcal)`, 'success');
      await loadNutritionView();
    } catch (err) {
      toast('Could not log food', err.message, 'error');
    }
  }

  async function handleDeleteFoodEntry(entryId) {
    try {
      await Api.deleteFoodEntry(entryId);
      toast('Entry removed', '', 'info');
      await loadNutritionView();
    } catch (err) {
      toast('Delete failed', err.message, 'error');
    }
  }

  // ==================== GROUP CLASSES & BOOKINGS ====================

  async function loadClassesView() {
    try {
      const available = await Api.getAvailableClasses();
      const classMap = new Map();
      available.forEach((c) => {
        classMap.set(c.id, c);
        rememberClassId(c.id);
      });

      // Also fetch user's bookings so we can track FULL / COMPLETED classes
      if (state.activeUser) {
        state.bookings = await Api.getUserBookings(state.activeUser.id);
        state.bookings.forEach((b) => rememberClassId(b.classId));
      } else {
        state.bookings = [];
      }

      // Fetch any tracked classes not already in available (e.g., FULL or COMPLETED)
      const trackedIds = getTrackedClassIds();
      const missingIds = trackedIds.filter((id) => !classMap.has(id));
      await Promise.all(
        missingIds.map(async (id) => {
          try {
            const cls = await Api.getClass(id);
            classMap.set(cls.id, cls);
          } catch {
            // Class no longer exists (e.g. fresh H2 DB)
          }
        })
      );

      state.classes = [...classMap.values()].sort(
        (a, b) => new Date(a.startTime) - new Date(b.startTime)
      );

      renderClassesGrid();
      renderMyBookings();
    } catch (err) {
      toast('Failed to load classes', err.message, 'error');
    }
  }

  function renderClassesGrid() {
    const grid = $('classesGrid');
    if (state.classes.length === 0) {
      grid.innerHTML =
        '<div class="empty-state">No group classes scheduled yet. Create one on the left to test bookings &amp; concurrency!</div>';
      return;
    }

    const statusBadge = (status) => {
      if (status === 'OPEN') return '<span class="badge badge-success">OPEN</span>';
      if (status === 'FULL') return '<span class="badge badge-gold">FULL</span>';
      if (status === 'COMPLETED') return '<span class="badge badge-blue">COMPLETED</span>';
      return `<span class="badge badge-danger">${status}</span>`;
    };

    grid.innerHTML = state.classes
      .map((c) => {
        const pct = Math.min(100, Math.round((c.bookedCount / c.maxCapacity) * 100));
        const isBookable = c.status === 'OPEN' && c.bookedCount < c.maxCapacity;
        const isCompletable = c.status === 'OPEN' || c.status === 'FULL';
        return `
          <div class="class-card">
            <div class="class-card-top">
              <div>
                <h4>${escapeHtml(c.title)}</h4>
                <div class="muted">${formatDateTime(c.startTime)}</div>
              </div>
              ${statusBadge(c.status)}
            </div>
            ${c.description ? `<div class="muted">${escapeHtml(c.description)}</div>` : ''}
            <div class="muted">${c.cardioType} · ${c.durationMinutes} min · Target Zone ${c.targetHeartRateZone}</div>
            <div>
              <div class="session-item-top" style="font-size:0.8rem;margin-bottom:4px;">
                <span>Capacity</span>
                <span>${c.bookedCount} / ${c.maxCapacity} spots</span>
              </div>
              <div class="capacity-bar">
                <div class="capacity-fill ${c.bookedCount >= c.maxCapacity ? 'full' : ''}" style="width:${pct}%"></div>
              </div>
            </div>
            <div class="class-actions">
              <button class="btn btn-primary btn-sm" data-book-class="${c.id}" ${!isBookable ? 'disabled' : ''}>Book Spot</button>
              <button class="btn btn-secondary btn-sm" data-complete-class="${c.id}" ${!isCompletable ? 'disabled' : ''}>Complete Class</button>
              <button class="btn btn-ghost btn-sm" data-race-class="${c.id}" ${!isBookable ? 'disabled' : ''} title="Fire 5 simultaneous bookings from 5 different users">⚡ Race Test (5×)</button>
            </div>
          </div>`;
      })
      .join('');

    grid.querySelectorAll('[data-book-class]').forEach((btn) =>
      btn.addEventListener('click', () => handleBookClass(Number(btn.dataset.bookClass)))
    );
    grid.querySelectorAll('[data-complete-class]').forEach((btn) =>
      btn.addEventListener('click', () => handleCompleteClass(Number(btn.dataset.completeClass)))
    );
    grid.querySelectorAll('[data-race-class]').forEach((btn) =>
      btn.addEventListener('click', () => handleConcurrencyDemo(Number(btn.dataset.raceClass)))
    );
  }

  function renderMyBookings() {
    const body = $('myBookingsBody');
    if (!state.activeUser) {
      body.innerHTML = '<tr><td colspan="5" class="empty-state">Select a user to view bookings.</td></tr>';
      return;
    }
    if (state.bookings.length === 0) {
      body.innerHTML = '<tr><td colspan="5" class="empty-state">No bookings yet.</td></tr>';
      return;
    }

    const badge = (s) => {
      if (s === 'CONFIRMED') return '<span class="badge badge-teal">CONFIRMED</span>';
      if (s === 'ATTENDED') return '<span class="badge badge-success">ATTENDED</span>';
      return '<span class="badge badge-danger">CANCELLED</span>';
    };

    body.innerHTML = state.bookings
      .map(
        (b) => `
        <tr>
          <td><strong>${escapeHtml(b.classTitle)}</strong></td>
          <td>${formatDateTime(b.classStartTime)}</td>
          <td>${formatDateTime(b.bookedAt)}</td>
          <td>${badge(b.status)}</td>
          <td>
            ${
              b.status === 'CONFIRMED'
                ? `<button class="btn btn-danger btn-sm" data-cancel-booking="${b.id}">Cancel</button>`
                : '<span class="muted">—</span>'
            }
          </td>
        </tr>`
      )
      .join('');

    body.querySelectorAll('[data-cancel-booking]').forEach((btn) =>
      btn.addEventListener('click', () => handleCancelBooking(Number(btn.dataset.cancelBooking)))
    );
  }

  async function handleCreateClass(e) {
    e.preventDefault();
    const f = e.target;
    let startTime = f.startTime.value;
    if (startTime && startTime.length === 16) startTime += ':00';

    try {
      const created = await Api.createClass({
        title: f.title.value.trim(),
        description: optionalString(f.description.value),
        startTime,
        durationMinutes: Number(f.durationMinutes.value),
        maxCapacity: Number(f.maxCapacity.value),
        cardioType: f.cardioType.value,
        targetHeartRateZone: Number(f.targetHeartRateZone.value),
      });
      rememberClassId(created.id);
      f.reset();
      $('classStartTimeInput').value = defaultFutureDateTime();
      toast('Class scheduled', `${created.title} (${created.maxCapacity} spots)`, 'success');
      await loadClassesView();
    } catch (err) {
      toast('Could not create class', err.message, 'error');
    }
  }

  async function handleBookClass(classId) {
    if (!requireActiveUser()) return;
    try {
      const booking = await Api.bookClass(classId, state.activeUser.id);
      toast('Spot confirmed!', `Booked "${booking.classTitle}".`, 'success');
      await loadClassesView();
    } catch (err) {
      toast('Booking rejected', err.message, 'error');
    }
  }

  async function handleCancelBooking(bookingId) {
    try {
      const res = await Api.cancelBooking(bookingId);
      toast('Booking cancelled', `Spot released for "${res.classTitle}".`, 'info');
      await loadClassesView();
    } catch (err) {
      toast('Cancellation denied', err.message, 'error');
    }
  }

  async function handleCompleteClass(classId) {
    try {
      const res = await Api.completeClass(classId);
      toast(
        'Class completed!',
        `${res.attendeesCount} attendee(s) received automatic workout sessions in their diary.`,
        'success'
      );
      await loadClassesView();
    } catch (err) {
      toast('Could not complete class', err.message, 'error');
    }
  }

  /**
   * Live Concurrency Demo: creates 5 fresh users and fires 5 parallel POST /book requests
   * against the selected class to demonstrate PESSIMISTIC_WRITE row locking in real time.
   */
  async function handleConcurrencyDemo(classId) {
    const out = $('raceDemoOutput');
    out.classList.remove('hidden');
    out.innerHTML = '<strong>Running live concurrency test...</strong> Creating 5 users and firing 5 simultaneous bookings...';

    try {
      const ts = Date.now().toString().slice(-5);
      const demoUsers = await Promise.all(
        [1, 2, 3, 4, 5].map((n) =>
          Api.createUser({
            username: `racer_${ts}_${n}`,
            email: `racer_${ts}_${n}@demo.local`,
            bodyWeightKg: 75,
            maxHeartRate: 195,
          })
        )
      );

      // Fire all 5 requests simultaneously
      const results = await Promise.all(
        demoUsers.map((u) =>
          Api.bookClass(classId, u.id)
            .then(() => ({ user: u.username, status: 201, msg: 'Booked (CONFIRMED)' }))
            .catch((err) => ({ user: u.username, status: err.status || 409, msg: err.message }))
        )
      );

      const succeeded = results.filter((r) => r.status === 201).length;
      const rejected = results.length - succeeded;

      out.innerHTML = `
        <div style="margin-bottom:8px;">
          <strong>⚡ Concurrency Race Result (Class #${classId}):</strong>
          <span class="badge badge-success">${succeeded} × 201 Created</span>
          <span class="badge badge-danger">${rejected} × Conflict/Rejected</span>
        </div>
        <div style="display:grid;gap:4px;">
          ${results
            .map(
              (r) =>
                `<div><code>${escapeHtml(r.user)}</code> → <strong>HTTP ${r.status}</strong>: ${escapeHtml(r.msg)}</div>`
            )
            .join('')}
        </div>`;

      await loadClassesView();
    } catch (err) {
      out.innerHTML = `<strong>Race test failed:</strong> ${escapeHtml(err.message)}`;
    }
  }

  // ==================== EXERCISE & MUSCLE GROUP CATALOG ====================

  async function loadCatalogView() {
    try {
      const equipment = $('filterEquipment').value;
      const muscleGroupId = $('filterMuscleGroup').value;
      const [exercises, muscleGroups] = await Promise.all([
        Api.getExercises({ equipment, muscleGroupId }),
        Api.getMuscleGroups(),
      ]);

      state.muscleGroups = muscleGroups;
      // Only overwrite full exercises cache when unfiltered
      if (!equipment && !muscleGroupId) {
        state.exercises = exercises;
        populateReferenceSelects();
      }

      const tbody = $('exercisesTableBody');
      if (exercises.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="empty-state">No exercises match this filter.</td></tr>';
      } else {
        tbody.innerHTML = exercises
          .map(
            (ex) => `
            <tr>
              <td>
                <strong>${escapeHtml(ex.name)}</strong>
                ${ex.description ? `<div class="muted">${escapeHtml(ex.description)}</div>` : ''}
              </td>
              <td><span class="badge badge-muted">${ex.equipment}</span></td>
              <td>
                ${ex.muscleGroups.map((m) => `<span class="badge badge-teal">${escapeHtml(m.name)}</span>`).join(' ')}
              </td>
              <td><button class="btn btn-danger btn-sm" data-del-ex="${ex.id}">Delete</button></td>
            </tr>`
          )
          .join('');
        tbody.querySelectorAll('[data-del-ex]').forEach((btn) =>
          btn.addEventListener('click', () => handleDeleteExercise(Number(btn.dataset.delEx)))
        );
      }

      $('muscleGroupChips').innerHTML = muscleGroups
        .map(
          (m) => `
          <span class="chip">
            ${escapeHtml(m.name)}
            <button type="button" data-del-mg="${m.id}" title="Delete muscle group">✕</button>
          </span>`
        )
        .join('');

      $('muscleGroupChips')
        .querySelectorAll('[data-del-mg]')
        .forEach((btn) =>
          btn.addEventListener('click', () => handleDeleteMuscleGroup(Number(btn.dataset.delMg)))
        );
    } catch (err) {
      toast('Catalog error', err.message, 'error');
    }
  }

  async function handleCreateExercise(e) {
    e.preventDefault();
    const f = e.target;
    const checkedMuscles = [...f.querySelectorAll('input[name="muscleGroupIds"]:checked')].map((el) =>
      Number(el.value)
    );
    try {
      const created = await Api.createExercise({
        name: f.name.value.trim(),
        description: optionalString(f.description.value),
        equipment: f.equipment.value,
        muscleGroupIds: checkedMuscles,
      });
      f.reset();
      toast('Exercise created', created.name, 'success');
      await loadReferenceData();
      await loadCatalogView();
    } catch (err) {
      toast('Could not create exercise', err.message, 'error');
    }
  }

  async function handleDeleteExercise(id) {
    try {
      await Api.deleteExercise(id);
      toast('Exercise deleted', '', 'info');
      await loadReferenceData();
      await loadCatalogView();
    } catch (err) {
      toast('Cannot delete exercise', err.message, 'error');
    }
  }

  async function handleCreateMuscleGroup(e) {
    e.preventDefault();
    const f = e.target;
    try {
      const created = await Api.createMuscleGroup({ name: f.name.value.trim().toUpperCase() });
      f.reset();
      toast('Muscle group added', created.name, 'success');
      await loadReferenceData();
      await loadCatalogView();
    } catch (err) {
      toast('Could not add muscle group', err.message, 'error');
    }
  }

  async function handleDeleteMuscleGroup(id) {
    try {
      await Api.deleteMuscleGroup(id);
      toast('Muscle group removed', 'Detached from all exercises.', 'info');
      await loadReferenceData();
      await loadCatalogView();
    } catch (err) {
      toast('Delete failed', err.message, 'error');
    }
  }
})();
