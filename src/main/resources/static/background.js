<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>TaskQuest - Геймифицированный трекер задач</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js"></script>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: transparent;
            color: #e2e8f0;
            overflow-x: hidden;
        }
        
        .glass {
            background: rgba(15, 23, 42, 0.7);
            backdrop-filter: blur(12px);
            border: 1px solid rgba(59, 130, 246, 0.2);
            box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
        }
        
        .glass-light {
            background: rgba(30, 41, 59, 0.6);
            backdrop-filter: blur(8px);
            border: 1px solid rgba(59, 130, 246, 0.15);
        }
        
        .btn-primary {
            background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
            color: white;
            padding: 0.75rem 1.5rem;
            border-radius: 0.5rem;
            border: none;
            cursor: pointer;
            font-weight: 600;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(59, 130, 246, 0.4);
        }
        
        .btn-primary:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(59, 130, 246, 0.6);
        }
        
        .btn-secondary {
            background: rgba(71, 85, 105, 0.6);
            color: #e2e8f0;
            padding: 0.75rem 1.5rem;
            border-radius: 0.5rem;
            border: 1px solid rgba(148, 163, 184, 0.3);
            cursor: pointer;
            font-weight: 600;
            transition: all 0.3s ease;
        }
        
        .btn-secondary:hover {
            background: rgba(71, 85, 105, 0.8);
            border-color: rgba(148, 163, 184, 0.5);
        }
        
        .input-field {
            background: rgba(30, 41, 59, 0.8);
            border: 1px solid rgba(59, 130, 246, 0.3);
            border-radius: 0.5rem;
            padding: 0.75rem 1rem;
            color: #e2e8f0;
            width: 100%;
            transition: all 0.3s ease;
        }
        
        .input-field:focus {
            outline: none;
            border-color: #3b82f6;
            box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
        }
        
        .card {
            background: rgba(30, 41, 59, 0.7);
            border: 1px solid rgba(59, 130, 246, 0.2);
            border-radius: 1rem;
            padding: 1.5rem;
            transition: all 0.3s ease;
        }
        
        .card:hover {
            transform: translateY(-4px);
            box-shadow: 0 12px 24px rgba(0, 0, 0, 0.4);
            border-color: rgba(59, 130, 246, 0.4);
        }
        
        .progress-bar {
            background: rgba(30, 41, 59, 0.8);
            border-radius: 9999px;
            height: 0.75rem;
            overflow: hidden;
            position: relative;
        }
        
        .progress-fill {
            background: linear-gradient(90deg, #3b82f6 0%, #06b6d4 100%);
            height: 100%;
            border-radius: 9999px;
            transition: width 0.5s ease;
            box-shadow: 0 0 10px rgba(59, 130, 246, 0.6);
        }
        
        .nav-item {
            padding: 0.75rem 1.5rem;
            cursor: pointer;
            border-radius: 0.5rem;
            transition: all 0.3s ease;
            color: #cbd5e1;
            font-weight: 500;
        }
        
        .nav-item:hover {
            background: rgba(59, 130, 246, 0.2);
            color: #60a5fa;
        }
        
        .nav-item.active {
            background: rgba(59, 130, 246, 0.3);
            color: #3b82f6;
            font-weight: 600;
        }
        
        .modal-overlay {
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: rgba(0, 0, 0, 0.7);
            backdrop-filter: blur(4px);
            display: flex;
            align-items: center;
            justify-content: center;
            z-index: 1000;
            opacity: 0;
            pointer-events: none;
            transition: opacity 0.3s ease;
        }
        
        .modal-overlay.active {
            opacity: 1;
            pointer-events: all;
        }
        
        .modal {
            background: rgba(15, 23, 42, 0.95);
            border: 1px solid rgba(59, 130, 246, 0.3);
            border-radius: 1rem;
            padding: 2rem;
            max-width: 600px;
            width: 90%;
            max-height: 90vh;
            overflow-y: auto;
            transform: scale(0.9);
            transition: transform 0.3s ease;
        }
        
        .modal-overlay.active .modal {
            transform: scale(1);
        }
        
        .notification {
            position: fixed;
            top: 2rem;
            right: 2rem;
            padding: 1rem 1.5rem;
            border-radius: 0.5rem;
            background: rgba(15, 23, 42, 0.95);
            border: 1px solid rgba(59, 130, 246, 0.3);
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
            z-index: 2000;
            transform: translateX(400px);
            transition: transform 0.3s ease;
        }
        
        .notification.show {
            transform: translateX(0);
        }
        
        .notification.success {
            border-color: rgba(34, 197, 94, 0.5);
        }
        
        .notification.error {
            border-color: rgba(239, 68, 68, 0.5);
        }
        
        .notification.info {
            border-color: rgba(59, 130, 246, 0.5);
        }
        
        .badge {
            display: inline-block;
            padding: 0.25rem 0.75rem;
            border-radius: 9999px;
            font-size: 0.75rem;
            font-weight: 600;
        }
        
        .badge-primary {
            background: rgba(59, 130, 246, 0.3);
            color: #60a5fa;
            border: 1px solid rgba(59, 130, 246, 0.5);
        }
        
        .badge-success {
            background: rgba(34, 197, 94, 0.3);
            color: #4ade80;
            border: 1px solid rgba(34, 197, 94, 0.5);
        }
        
        .badge-warning {
            background: rgba(234, 179, 8, 0.3);
            color: #facc15;
            border: 1px solid rgba(234, 179, 8, 0.5);
        }
        
        .badge-danger {
            background: rgba(239, 68, 68, 0.3);
            color: #f87171;
            border: 1px solid rgba(239, 68, 68, 0.5);
        }
        
        .stat-card {
            background: linear-gradient(135deg, rgba(59, 130, 246, 0.2) 0%, rgba(37, 99, 235, 0.1) 100%);
            border: 1px solid rgba(59, 130, 246, 0.3);
            border-radius: 1rem;
            padding: 1.5rem;
            position: relative;
            overflow: hidden;
        }
        
        .stat-card::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 3px;
            background: linear-gradient(90deg, #3b82f6, #06b6d4);
        }
        
        .task-item {
            background: rgba(30, 41, 59, 0.6);
            border: 1px solid rgba(59, 130, 246, 0.2);
            border-radius: 0.75rem;
            padding: 1rem;
            margin-bottom: 0.75rem;
            transition: all 0.3s ease;
            cursor: pointer;
        }
        
        .task-item:hover {
            border-color: rgba(59, 130, 246, 0.4);
            transform: translateX(4px);
        }
        
        .task-item.completed {
            opacity: 0.6;
            text-decoration: line-through;
        }
        
        .habit-card {
            background: rgba(30, 41, 59, 0.6);
            border: 1px solid rgba(59, 130, 246, 0.2);
            border-radius: 1rem;
            padding: 1.25rem;
            transition: all 0.3s ease;
        }
        
        .habit-card:hover {
            border-color: rgba(59, 130, 246, 0.4);
            box-shadow: 0 8px 16px rgba(0, 0, 0, 0.3);
        }
        
        .achievement-card {
            background: rgba(30, 41, 59, 0.7);
            border: 1px solid rgba(59, 130, 246, 0.2);
            border-radius: 1rem;
            padding: 1.5rem;
            text-align: center;
            transition: all 0.3s ease;
        }
        
        .achievement-card.unlocked {
            border-color: rgba(234, 179, 8, 0.5);
            box-shadow: 0 0 20px rgba(234, 179, 8, 0.3);
        }
        
        .achievement-card.locked {
            opacity: 0.5;
            filter: grayscale(1);
        }
        
        .avatar-preview {
            width: 120px;
            height: 120px;
            border-radius: 50%;
            background: linear-gradient(135deg, #3b82f6, #06b6d4);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 3rem;
            border: 3px solid rgba(59, 130, 246, 0.5);
            box-shadow: 0 8px 24px rgba(59, 130, 246, 0.4);
        }
        
        .pet-container {
            background: linear-gradient(135deg, rgba(59, 130, 246, 0.2), rgba(6, 182, 212, 0.2));
            border: 2px solid rgba(59, 130, 246, 0.3);
            border-radius: 1rem;
            padding: 2rem;
            text-align: center;
        }
        
        .pet-emoji {
            font-size: 5rem;
            animation: bounce 2s infinite;
        }
        
        @keyframes bounce {
            0%, 100% { transform: translateY(0); }
            50% { transform: translateY(-10px); }
        }
        
        .pomodoro-timer {
            font-size: 4rem;
            font-weight: 700;
            color: #60a5fa;
            text-align: center;
            text-shadow: 0 0 20px rgba(59, 130, 246, 0.6);
        }
        
        .shop-item {
            background: rgba(30, 41, 59, 0.7);
            border: 1px solid rgba(59, 130, 246, 0.2);
            border-radius: 1rem;
            padding: 1.25rem;
            text-align: center;
            transition: all 0.3s ease;
            cursor: pointer;
        }
        
        .shop-item:hover {
            border-color: rgba(59, 130, 246, 0.4);
            transform: scale(1.05);
        }
        
        .inventory-item {
            background: rgba(30, 41, 59, 0.6);
            border: 1px solid rgba(59, 130, 246, 0.2);
            border-radius: 0.75rem;
            padding: 1rem;
            display: flex;
            align-items: center;
            gap: 1rem;
            transition: all 0.3s ease;
        }
        
        .inventory-item.equipped {
            border-color: rgba(234, 179, 8, 0.5);
            background: rgba(234, 179, 8, 0.1);
        }
        
        .scrollbar-thin::-webkit-scrollbar {
            width: 6px;
        }
        
        .scrollbar-thin::-webkit-scrollbar-track {
            background: rgba(30, 41, 59, 0.5);
            border-radius: 3px;
        }
        
        .scrollbar-thin::-webkit-scrollbar-thumb {
            background: rgba(59, 130, 246, 0.5);
            border-radius: 3px;
        }
        
        .scrollbar-thin::-webkit-scrollbar-thumb:hover {
            background: rgba(59, 130, 246, 0.7);
        }
        
        .loading-spinner {
            border: 3px solid rgba(59, 130, 246, 0.3);
            border-top: 3px solid #3b82f6;
            border-radius: 50%;
            width: 40px;
            height: 40px;
            animation: spin 1s linear infinite;
        }
        
        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }
        
        .glow {
            animation: glow 2s ease-in-out infinite;
        }
        
        @keyframes glow {
            0%, 100% { box-shadow: 0 0 10px rgba(59, 130, 246, 0.5); }
            50% { box-shadow: 0 0 20px rgba(59, 130, 246, 0.8); }
        }
        
        .fade-in {
            animation: fadeIn 0.5s ease-in;
        }
        
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }
        
        .priority-low { border-left: 4px solid #22c55e; }
        .priority-medium { border-left: 4px solid #eab308; }
        .priority-high { border-left: 4px solid #f97316; }
        .priority-critical { border-left: 4px solid #ef4444; }
        
        .difficulty-easy { color: #4ade80; }
        .difficulty-medium { color: #facc15; }
        .difficulty-hard { color: #fb923c; }
        .difficulty-extreme { color: #f87171; }
        
        .tag {
            display: inline-block;
            padding: 0.25rem 0.5rem;
            background: rgba(59, 130, 246, 0.2);
            border: 1px solid rgba(59, 130, 246, 0.3);
            border-radius: 0.25rem;
            font-size: 0.75rem;
            margin-right: 0.25rem;
            margin-bottom: 0.25rem;
        }
        
        .level-badge {
            background: linear-gradient(135deg, #3b82f6, #06b6d4);
            color: white;
            padding: 0.5rem 1rem;
            border-radius: 9999px;
            font-weight: 700;
            font-size: 1.25rem;
            box-shadow: 0 4px 12px rgba(59, 130, 246, 0.5);
        }
        
        .xp-bar {
            background: rgba(30, 41, 59, 0.8);
            border-radius: 9999px;
            height: 1.5rem;
            overflow: hidden;
            position: relative;
            border: 2px solid rgba(59, 130, 246, 0.3);
        }
        
        .xp-fill {
            background: linear-gradient(90deg, #3b82f6, #06b6d4, #3b82f6);
            background-size: 200% 100%;
            height: 100%;
            border-radius: 9999px;
            transition: width 0.5s ease;
            animation: shimmer 2s linear infinite;
        }
        
        @keyframes shimmer {
            0% { background-position: 200% 0; }
            100% { background-position: -200% 0; }
        }
        
        .currency-display {
            display: inline-flex;
            align-items: center;
            gap: 0.5rem;
            padding: 0.5rem 1rem;
            background: rgba(59, 130, 246, 0.2);
            border: 1px solid rgba(59, 130, 246, 0.3);
            border-radius: 9999px;
            font-weight: 600;
        }
        
        .tab-button {
            padding: 0.75rem 1.5rem;
            background: transparent;
            border: none;
            color: #94a3b8;
            font-weight: 600;
            cursor: pointer;
            border-bottom: 2px solid transparent;
            transition: all 0.3s ease;
        }
        
        .tab-button:hover {
            color: #60a5fa;
        }
        
        .tab-button.active {
            color: #3b82f6;
            border-bottom-color: #3b82f6;
        }
        
        .grid-auto {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
            gap: 1rem;
        }
        
        .grid-2 {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 1rem;
        }
        
        .grid-3 {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 1rem;
        }
        
        .grid-4 {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 1rem;
        }
        
        @media (max-width: 1024px) {
            .grid-4 { grid-template-columns: repeat(2, 1fr); }
            .grid-3 { grid-template-columns: repeat(2, 1fr); }
        }
        
        @media (max-width: 640px) {
            .grid-4, .grid-3, .grid-2 { grid-template-columns: 1fr; }
            .pomodoro-timer { font-size: 3rem; }
            .avatar-preview { width: 80px; height: 80px; font-size: 2rem; }
        }
        
        .report-section {
            background: rgba(30, 41, 59, 0.6);
            border: 1px solid rgba(59, 130, 246, 0.2);
            border-radius: 1rem;
            padding: 1.5rem;
            margin-bottom: 1rem;
        }
        
        .chart-bar {
            background: rgba(59, 130, 246, 0.3);
            border-radius: 0.25rem;
            transition: all 0.3s ease;
        }
        
        .chart-bar:hover {
            background: rgba(59, 130, 246, 0.5);
        }
    </style>
</head>
<body>
    <div id="app"></div>

    <script>
        const API_BASE = 'http://localhost:8080/';
        
        const state = {
            token: localStorage.getItem('token'),
            user: null,
            currentView: 'login',
            dashboard: null,
            tasks: [],
            habits: [],
            achievements: [],
            shopItems: [],
            inventory: [],
            currency: { coins: 0, gems: 0 },
            pet: null,
            avatar: null,
            pomodoroActive: false,
            pomodoroTime: 1500,
            pomodoroInterval: null,
            reports: [],
            taskGroups: [],
            equipmentPresets: [],
            selectedTask: null,
            selectedHabit: null,
            notifications: []
        };
        
        async function apiRequest(endpoint, options = {}) {
            const headers = {
                'Content-Type': 'application/json',
                ...options.headers
            };
            
            if (state.token && !endpoint.includes('/auth/')) {
                headers['Authorization'] = `Bearer ${state.token}`;
            }
            
            try {
                const response = await fetch(`${API_BASE}${endpoint}`, {
                    ...options,
                    headers
                });
                
                if (!response.ok) {
                    throw new Error(`HTTP error! status: ${response.status}`);
                }
                
                return await response.json();
            } catch (error) {
                console.error('API Error:', error);
                showNotification(error.message, 'error');
                throw error;
            }
        }
        
        async function login(username, password) {
            const data = await apiRequest('/api/auth/login', {
                method: 'POST',
                body: JSON.stringify({ username, password })
            });
            
            state.token = data.token;
            localStorage.setItem('token', data.token);
            state.user = { id: data.id, username: data.username, email: data.email, level: data.level, xp: data.xp };
            showNotification('Вход выполнен успешно!', 'success');
            navigate('dashboard');
            await loadDashboard();
        }
        
        async function register(username, email, password, fullName) {
            const data = await apiRequest('/api/auth/register', {
                method: 'POST',
                body: JSON.stringify({ username, email, password, fullName })
            });
            
            state.token = data.token;
            localStorage.setItem('token', data.token);
            state.user = { id: data.id, username: data.username, email: data.email, level: data.level, xp: data.xp };
            showNotification('Регистрация успешна!', 'success');
            navigate('dashboard');
            await loadDashboard();
        }
        
        function logout() {
            state.token = null;
            state.user = null;
            localStorage.removeItem('token');
            navigate('login');
            showNotification('Вы вышли из системы', 'info');
        }
        
        async function loadDashboard() {
            try {
                const data = await apiRequest('/api/dashboard');
                state.dashboard = data;
                state.user = data.profile;
                state.avatar = data.avatar;
                state.currency = data.currency;
                state.pet = data.pet;
                state.tasks = data.tasks || [];
                state.habits = data.habits || [];
                state.achievements = data.achievements || [];
                render();
            } catch (error) {
                console.error('Failed to load dashboard:', error);
            }
        }
        
        async function loadTasks() {
            try {
                const tasks = await apiRequest('/api/tasks');
                state.tasks = tasks;
                render();
            } catch (error) {
                console.error('Failed to load tasks:', error);
            }
        }
        
        async function createTask(taskData) {
            try {
                const task = await apiRequest('/api/tasks', {
                    method: 'POST',
                    body: JSON.stringify(taskData)
                });
                showNotification('Задача создана!', 'success');
                await loadTasks();
                return task;
            } catch (error) {
                console.error('Failed to create task:', error);
            }
        }
        
        async function completeTask(taskId) {
            try {
                const result = await apiRequest(`/api/tasks/${taskId}/complete`, {
                    method: 'PUT'
                });
                showNotification(`Задача выполнена! +${result.xpEarned} XP`, 'success');
                await loadTasks();
                await loadDashboard();
            } catch (error) {
                console.error('Failed to complete task:', error);
            }
        }
        
        async function deleteTask(taskId) {
            try {
                await apiRequest(`/api/tasks/${taskId}`, { method: 'DELETE' });
                showNotification('Задача удалена', 'info');
                await loadTasks();
            } catch (error) {
                console.error('Failed to delete task:', error);
            }
        }
        
        async function loadHabits() {
            try {
                const habits = await apiRequest('/api/habits');
                state.habits = habits;
                render();
            } catch (error) {
                console.error('Failed to load habits:', error);
            }
        }
        
        async function createHabit(habitData) {
            try {
                const habit = await apiRequest('/api/habits', {
                    method: 'POST',
                    body: JSON.stringify(habitData)
                });
                showNotification('Привычка создана!', 'success');
                await loadHabits();
                return habit;
            } catch (error) {
                console.error('Failed to create habit:', error);
            }
        }
        
        async function completeHabit(habitId, count = 1) {
            try {
                await apiRequest('/api/habits/complete', {
                    method: 'POST',
                    body: JSON.stringify({ habitId, count })
                });
                showNotification('Привычка отмечена!', 'success');
                await loadHabits();
                await loadDashboard();
            } catch (error) {
                console.error('Failed to complete habit:', error);
            }
        }
        
        async function loadShop() {
            try {
                const items = await apiRequest('/api/shop/items');
                state.shopItems = items;
                render();
            } catch (error) {
                console.error('Failed to load shop:', error);
            }
        }
        
        async function loadInventory() {
            try {
                const inventory = await apiRequest('/api/shop/inventory/detailed');
                state.inventory = inventory;
                render();
            } catch (error) {
                console.error('Failed to load inventory:', error);
            }
        }
        
        async function purchaseItem(itemId, currency) {
            try {
                await apiRequest('/api/shop/purchase', {
                    method: 'POST',
                    body: JSON.stringify({ itemId, currency })
                });
                showNotification('Предмет куплен!', 'success');
                await loadShop();
                await loadInventory();
                await loadDashboard();
            } catch (error) {
                console.error('Failed to purchase item:', error);
            }
        }
        
        async function equipItem(itemCode) {
            try {
                await apiRequest('/api/avatar/equip', {
                    method: 'POST',
                    body: JSON.stringify({ itemCode })
                });
                showNotification('Предмет экипирован!', 'success');
                await loadInventory();
                await loadDashboard();
            } catch (error) {
                console.error('Failed to equip item:', error);
            }
        }
        
        async function unequipItem(itemCode) {
            try {
                await apiRequest('/api/avatar/unequip', {
                    method: 'POST',
                    body: JSON.stringify({ itemCode })
                });
                showNotification('Предмет снят', 'info');
                await loadInventory();
                await loadDashboard();
            } catch (error) {
                console.error('Failed to unequip item:', error);
            }
        }
        
        async function interactWithPet(action) {
            try {
                await apiRequest('/api/pet/interact', {
                    method: 'POST',
                    body: JSON.stringify({ action })
                });
                showNotification(`Вы ${getPetActionText(action)}!`, 'success');
                await loadDashboard();
            } catch (error) {
                console.error('Failed to interact with pet:', error);
            }
        }
        
        function getPetActionText(action) {
            const actions = {
                FEED: 'покормили питомца',
                PLAY: 'поиграли с питомцем',
                PET: 'погладили питомца',
                WALK: 'выгуляли питомца'
            };
            return actions[action] || 'взаимодействовали с питомцем';
        }
        
        function startPomodoro(taskId, duration = 25) {
            state.pomodoroActive = true;
            state.pomodoroTime = duration * 60;
            state.selectedTask = state.tasks.find(t => t.id === taskId);
            
            state.pomodoroInterval = setInterval(() => {
                if (state.pomodoroTime > 0) {
                    state.pomodoroTime--;
                    render();
                } else {
                    completePomodoro();
                }
            }, 1000);
            
            render();
        }
        
        async function completePomodoro() {
            clearInterval(state.pomodoroInterval);
            state.pomodoroActive = false;
            
            if (state.selectedTask) {
                try {
                    const result = await apiRequest('/api/pomodoro/complete', {
                        method: 'POST',
                        body: JSON.stringify({ taskId: state.selectedTask.id })
                    });
                    showNotification(`Помодоро завершено! +${result.earnedXp} XP, +${result.earnedCoins} монет`, 'success');
                    await loadDashboard();
                } catch (error) {
                    console.error('Failed to complete pomodoro:', error);
                }
            }
            
            state.selectedTask = null;
            render();
        }
        
        function cancelPomodoro() {
            clearInterval(state.pomodoroInterval);
            state.pomodoroActive = false;
            state.selectedTask = null;
            state.pomodoroTime = 1500;
            render();
        }
        
        function formatTime(seconds) {
            const mins = Math.floor(seconds / 60);
            const secs = seconds % 60;
            return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
        }
        
        async function loadAchievements() {
            try {
                const achievements = await apiRequest('/api/achievements');
                state.achievements = achievements;
                render();
            } catch (error) {
                console.error('Failed to load achievements:', error);
            }
        }
        
        async function generateReport(reportData) {
            try {
                const report = await apiRequest('/api/reports/generate', {
                    method: 'POST',
                    body: JSON.stringify(reportData)
                });
                showNotification('Отчет сгенерирован!', 'success');
                await loadReports();
                return report;
            } catch (error) {
                console.error('Failed to generate report:', error);
            }
        }
        
        async function loadReports() {
            try {
                const reports = await apiRequest('/api/reports');
                state.reports = reports;
                render();
            } catch (error) {
                console.error('Failed to load reports:', error);
            }
        }
        
        async function loadTaskGroups() {
            try {
                const groups = await apiRequest('/api/task-groups');
                state.taskGroups = groups;
                render();
            } catch (error) {
                console.error('Failed to load task groups:', error);
            }
        }
        
        async function createTaskGroup(groupData) {
            try {
                const group = await apiRequest('/api/task-groups', {
                    method: 'POST',
                    body: JSON.stringify(groupData)
                });
                showNotification('Группа создана!', 'success');
                await loadTaskGroups();
                return group;
            } catch (error) {
                console.error('Failed to create task group:', error);
            }
        }
        
        function showNotification(message, type = 'info') {
            const notification = document.createElement('div');
            notification.className = `notification ${type}`;
            notification.innerHTML = `
                <div style="display: flex; align-items: center; gap: 0.75rem;">
                    <span style="font-size: 1.5rem;">
                        ${type === 'success' ? '✓' : type === 'error' ? '✗' : 'ℹ'}
                    </span>
                    <span>${message}</span>
                </div>
            `;
            
            document.body.appendChild(notification);
            
            setTimeout(() => notification.classList.add('show'), 100);
            
            setTimeout(() => {
                notification.classList.remove('show');
                setTimeout(() => notification.remove(), 300);
            }, 3000);
        }
        
        function navigate(view) {
            state.currentView = view;
            
            if (view === 'tasks' && state.token) loadTasks();
            else if (view === 'habits' && state.token) loadHabits();
            else if (view === 'shop' && state.token) loadShop();
            else if (view === 'inventory' && state.token) loadInventory();
            else if (view === 'achievements' && state.token) loadAchievements();
            else if (view === 'reports' && state.token) loadReports();
            else if (view === 'dashboard' && state.token) loadDashboard();
            
            render();
        }
        
        function openModal(modalId) {
            const modal = document.getElementById(modalId);
            if (modal) modal.classList.add('active');
        }
        
        function closeModal(modalId) {
            const modal = document.getElementById(modalId);
            if (modal) modal.classList.remove('active');
        }
        
        function renderLoginPage() {
            return `
                <div style="min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 2rem;">
                    <div class="glass" style="max-width: 500px; width: 100%; padding: 3rem; border-radius: 1.5rem;">
                        <div style="text-align: center; margin-bottom: 2rem;">
                            <h1 style="font-size: 2.5rem; font-weight: 700; background: linear-gradient(135deg, #3b82f6, #06b6d4); -webkit-background-clip: text; -webkit-text-fill-color: transparent; margin-bottom: 0.5rem;">
                                TaskQuest
                            </h1>
                            <p style="color: #94a3b8; font-size: 1.125rem;">Геймифицированный трекер задач</p>
                        </div>
                        
                        <div id="loginForm">
                            <div style="margin-bottom: 1.5rem;">
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Имя пользователя
                                </label>
                                <input type="text" id="loginUsername" class="input-field" placeholder="Введите имя пользователя">
                            </div>
                            
                            <div style="margin-bottom: 2rem;">
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Пароль
                                </label>
                                <input type="password" id="loginPassword" class="input-field" placeholder="Введите пароль">
                            </div>
                            
                            <button class="btn-primary" style="width: 100%; margin-bottom: 1rem;" onclick="handleLogin()">
                                Войти
                            </button>
                            
                            <button class="btn-secondary" style="width: 100%;" onclick="showRegisterForm()">
                                Зарегистрироваться
                            </button>
                        </div>
                        
                        <div id="registerForm" style="display: none;">
                            <div style="margin-bottom: 1rem;">
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Имя пользователя
                                </label>
                                <input type="text" id="regUsername" class="input-field" placeholder="Введите имя пользователя">
                            </div>
                            
                            <div style="margin-bottom: 1rem;">
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Email
                                </label>
                                <input type="email" id="regEmail" class="input-field" placeholder="Введите email">
                            </div>
                            
                            <div style="margin-bottom: 1rem;">
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Полное имя (опционально)
                                </label>
                                <input type="text" id="regFullName" class="input-field" placeholder="Введите полное имя">
                            </div>
                            
                            <div style="margin-bottom: 2rem;">
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Пароль
                                </label>
                                <input type="password" id="regPassword" class="input-field" placeholder="Введите пароль (минимум 6 символов)">
                            </div>
                            
                            <button class="btn-primary" style="width: 100%; margin-bottom: 1rem;" onclick="handleRegister()">
                                Создать аккаунт
                            </button>
                            
                            <button class="btn-secondary" style="width: 100%;" onclick="showLoginForm()">
                                Назад к входу
                            </button>
                        </div>
                    </div>
                </div>
            `;
        }
        
        function renderDashboard() {
            const user = state.user || {};
            const currency = state.currency || { coins: 0, gems: 0 };
            const pet = state.pet || { name: 'Питомец', type: '🐉', level: 1, happiness: 50, health: 80 };
            
            return `
                <div style="min-height: 100vh; padding: 2rem;">
                    <div style="max-width: 1400px; margin: 0 auto;">
                        ${renderHeader()}
                        
                        <div class="fade-in" style="margin-top: 2rem;">
                            <div style="display: flex; gap: 2rem; margin-bottom: 2rem; flex-wrap: wrap;">
                                <div class="stat-card" style="flex: 1; min-width: 200px;">
                                    <div style="font-size: 0.875rem; color: #94a3b8; margin-bottom: 0.5rem;">Уровень</div>
                                    <div style="font-size: 2.5rem; font-weight: 700; color: #60a5fa;">${user.level || 1}</div>
                                </div>
                                
                                <div class="stat-card" style="flex: 1; min-width: 200px;">
                                    <div style="font-size: 0.875rem; color: #94a3b8; margin-bottom: 0.5rem;">Опыт</div>
                                    <div style="font-size: 1.5rem; font-weight: 700; color: #60a5fa; margin-bottom: 0.5rem;">
                                        ${user.xp || 0} / ${user.nextLevelXp || 100}
                                    </div>
                                    <div class="xp-bar">
                                        <div class="xp-fill" style="width: ${user.xpProgressPercent || 0}%;"></div>
                                    </div>
                                </div>
                                
                                <div class="stat-card" style="flex: 1; min-width: 200px;">
                                    <div style="font-size: 0.875rem; color: #94a3b8; margin-bottom: 0.5rem;">Выполнено задач</div>
                                    <div style="font-size: 2.5rem; font-weight: 700; color: #22c55e;">${user.completedTasksCount || 0}</div>
                                </div>
                                
                                <div class="stat-card" style="flex: 1; min-width: 200px;">
                                    <div style="font-size: 0.875rem; color: #94a3b8; margin-bottom: 0.5rem;">Серия дней</div>
                                    <div style="font-size: 2.5rem; font-weight: 700; color: #f97316;">🔥 ${user.streakDays || 0}</div>
                                </div>
                            </div>
                            
                            <div class="grid-2" style="gap: 2rem; margin-bottom: 2rem;">
                                <div class="glass" style="padding: 2rem; border-radius: 1rem;">
                                    <h2 style="font-size: 1.5rem; font-weight: 700; margin-bottom: 1.5rem; color: #60a5fa;">
                                        📋 Активные задачи
                                    </h2>
                                    <div style="max-height: 400px; overflow-y: auto;" class="scrollbar-thin">
                                        ${renderTaskList(state.tasks.filter(t => !t.completed).slice(0, 5))}
                                    </div>
                                    <button class="btn-primary" style="width: 100%; margin-top: 1rem;" onclick="navigate('tasks')">
                                        Все задачи
                                    </button>
                                </div>
                                
                                <div class="glass" style="padding: 2rem; border-radius: 1rem;">
                                    <h2 style="font-size: 1.5rem; font-weight: 700; margin-bottom: 1.5rem; color: #60a5fa;">
                                        🎯 Привычки
                                    </h2>
                                    <div style="max-height: 400px; overflow-y: auto;" class="scrollbar-thin">
                                        ${renderHabitList(state.habits.slice(0, 5))}
                                    </div>
                                    <button class="btn-primary" style="width: 100%; margin-top: 1rem;" onclick="navigate('habits')">
                                        Все привычки
                                    </button>
                                </div>
                            </div>
                            
                            <div class="grid-2" style="gap: 2rem;">
                                <div class="pet-container">
                                    <div class="pet-emoji">${pet.type || '🐉'}</div>
                                    <h3 style="font-size: 1.5rem; font-weight: 700; margin: 1rem 0; color: #60a5fa;">
                                        ${pet.name || 'Ваш питомец'}
                                    </h3>
                                    <div style="margin-bottom: 1rem;">
                                        <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                                            <span>Счастье:</span>
                                            <span>${pet.happiness || 50}%</span>
                                        </div>
                                        <div class="progress-bar">
                                            <div class="progress-fill" style="width: ${pet.happiness || 50}%;"></div>
                                        </div>
                                    </div>
                                    <div style="margin-bottom: 1.5rem;">
                                        <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                                            <span>Здоровье:</span>
                                            <span>${pet.health || 80}%</span>
                                        </div>
                                        <div class="progress-bar">
                                            <div class="progress-fill" style="width: ${pet.health || 80}%; background: linear-gradient(90deg, #22c55e, #4ade80);"></div>
                                        </div>
                                    </div>
                                    <div style="display: flex; gap: 0.5rem; flex-wrap: wrap;">
                                        <button class="btn-secondary" onclick="interactWithPet('FEED')">🍖 Покормить</button>
                                        <button class="btn-secondary" onclick="interactWithPet('PLAY')">🎾 Играть</button>
                                        <button class="btn-secondary" onclick="interactWithPet('PET')">❤️ Погладить</button>
                                        <button class="btn-secondary" onclick="interactWithPet('WALK')">🚶 Выгулять</button>
                                    </div>
                                </div>
                                
                                <div class="glass" style="padding: 2rem; border-radius: 1rem;">
                                    <h2 style="font-size: 1.5rem; font-weight: 700; margin-bottom: 1.5rem; color: #60a5fa;">
                                        🏆 Последние достижения
                                    </h2>
                                    <div style="max-height: 400px; overflow-y: auto;" class="scrollbar-thin">
                                        ${renderAchievementsList(state.achievements.filter(a => a.unlocked).slice(0, 6))}
                                    </div>
                                    <button class="btn-primary" style="width: 100%; margin-top: 1rem;" onclick="navigate('achievements')">
                                        Все достижения
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            `;
        }
        
        function renderHeader() {
            const user = state.user || {};
            const currency = state.currency || { coins: 0, gems: 0 };
            
            return `
                <div class="glass" style="padding: 1.5rem; border-radius: 1rem; margin-bottom: 2rem;">
                    <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem;">
                        <div style="display: flex; align-items: center; gap: 1.5rem;">
                            <div class="avatar-preview">
                                ${user.username ? user.username.charAt(0).toUpperCase() : '?'}
                            </div>
                            <div>
                                <h2 style="font-size: 1.5rem; font-weight: 700; color: #e2e8f0;">
                                    ${user.fullName || user.username || 'Пользователь'}
                                </h2>
                                <div style="display: flex; gap: 1rem; margin-top: 0.5rem;">
                                    <span class="level-badge">LVL ${user.level || 1}</span>
                                    <div class="currency-display">
                                        <span>🪙</span>
                                        <span>${currency.coins || 0}</span>
                                    </div>
                                    <div class="currency-display">
                                        <span>💎</span>
                                        <span>${currency.gems || 0}</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                        
                        <div style="display: flex; gap: 1rem; flex-wrap: wrap;">
                            <button class="btn-secondary" onclick="navigate('dashboard')">
                                🏠 Дашборд
                            </button>
                            <button class="btn-secondary" onclick="navigate('tasks')">
                                📋 Задачи
                            </button>
                            <button class="btn-secondary" onclick="navigate('habits')">
                                🎯 Привычки
                            </button>
                            <button class="btn-secondary" onclick="navigate('shop')">
                                🛒 Магазин
                            </button>
                            <button class="btn-secondary" onclick="navigate('achievements')">
                                🏆 Достижения
                            </button>
                            <button class="btn-secondary" onclick="logout()">
                                🚪 Выход
                            </button>
                        </div>
                    </div>
                </div>
            `;
        }
        
        function renderTaskList(tasks) {
            if (!tasks || tasks.length === 0) {
                return '<div style="text-align: center; padding: 2rem; color: #64748b;">Нет задач</div>';
            }
            
            return tasks.map(task => `
                <div class="task-item priority-${task.priority.toLowerCase()} ${task.completed ? 'completed' : ''}" 
                     onclick="handleTaskClick(${task.id})">
                    <div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 0.5rem;">
                        <h3 style="font-size: 1.125rem; font-weight: 600; color: #e2e8f0;">
                            ${task.title}
                        </h3>
                        <span class="badge badge-${getPriorityColor(task.priority)}">
                            ${task.priority}
                        </span>
                    </div>
                    ${task.description ? `<p style="color: #94a3b8; margin-bottom: 0.5rem; font-size: 0.875rem;">${task.description}</p>` : ''}
                    <div style="display: flex; gap: 0.5rem; align-items: center; flex-wrap: wrap;">
                        ${task.category ? `<span class="badge badge-primary">${task.categoryIcon} ${task.category}</span>` : ''}
                        ${task.dueDate ? `<span style="font-size: 0.75rem; color: #64748b;">📅 ${formatDate(task.dueDate)}</span>` : ''}
                        ${task.xpReward ? `<span style="font-size: 0.75rem; color: #60a5fa;">⭐ ${task.xpReward} XP</span>` : ''}
                        ${task.coinReward ? `<span style="font-size: 0.75rem; color: #facc15;">🪙 ${task.coinReward}</span>` : ''}
                    </div>
                    ${task.tags && task.tags.length > 0 ? `
                        <div style="margin-top: 0.5rem;">
                            ${task.tags.map(tag => `<span class="tag">#${tag}</span>`).join('')}
                        </div>
                    ` : ''}
                    <div style="display: flex; gap: 0.5rem; margin-top: 0.75rem;">
                        ${!task.completed ? `
                            <button class="btn-primary" style="font-size: 0.875rem; padding: 0.5rem 1rem;" 
                                    onclick="event.stopPropagation(); completeTask(${task.id})">
                                ✓ Выполнить
                            </button>
                            <button class="btn-secondary" style="font-size: 0.875rem; padding: 0.5rem 1rem;" 
                                    onclick="event.stopPropagation(); startPomodoro(${task.id})">
                                🍅 Pomodoro
                            </button>
                        ` : ''}
                        <button class="btn-secondary" style="font-size: 0.875rem; padding: 0.5rem 1rem;" 
                                onclick="event.stopPropagation(); deleteTask(${task.id})">
                            🗑️ Удалить
                        </button>
                    </div>
                </div>
            `).join('');
        }
        
        function renderHabitList(habits) {
            if (!habits || habits.length === 0) {
                return '<div style="text-align: center; padding: 2rem; color: #64748b;">Нет привычек</div>';
            }
            
            return habits.map(habit => `
                <div class="habit-card">
                    <div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 0.75rem;">
                        <h3 style="font-size: 1.125rem; font-weight: 600; color: #e2e8f0;">
                            ${habit.title}
                        </h3>
                        <span class="badge badge-${getDifficultyColor(habit.difficulty)} difficulty-${habit.difficulty.toLowerCase()}">
                            ${habit.difficulty}
                        </span>
                    </div>
                    ${habit.description ? `<p style="color: #94a3b8; margin-bottom: 0.75rem; font-size: 0.875rem;">${habit.description}</p>` : ''}
                    <div style="display: flex; gap: 0.5rem; margin-bottom: 0.75rem; flex-wrap: wrap;">
                        <span class="badge badge-primary">${habit.category}</span>
                        <span class="badge badge-primary">${habit.frequency}</span>
                        <span style="font-size: 0.75rem; color: #60a5fa;">⭐ ${habit.rewardXp} XP</span>
                        <span style="font-size: 0.75rem; color: #facc15;">🪙 ${habit.rewardCoins}</span>
                    </div>
                    <div style="margin-bottom: 0.75rem;">
                        <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem; font-size: 0.875rem;">
                            <span>Прогресс:</span>
                            <span>${habit.currentStreak || 0} / ${habit.targetCount || 1}</span>
                        </div>
                        <div class="progress-bar">
                            <div class="progress-fill" style="width: ${Math.min(((habit.currentStreak || 0) / (habit.targetCount || 1)) * 100, 100)}%;"></div>
                        </div>
                    </div>
                    <button class="btn-primary" style="width: 100%; font-size: 0.875rem;" 
                            onclick="completeHabit(${habit.id})">
                        ✓ Отметить выполнение
                    </button>
                </div>
            `).join('');
        }
        
        function renderAchievementsList(achievements) {
            if (!achievements || achievements.length === 0) {
                return '<div style="text-align: center; padding: 2rem; color: #64748b;">Нет достижений</div>';
            }
            
            return achievements.map(achievement => `
                <div class="achievement-card ${achievement.unlocked ? 'unlocked' : 'locked'}">
                    <div style="font-size: 3rem; margin-bottom: 0.5rem;">
                        ${achievement.unlocked ? '🏆' : '🔒'}
                    </div>
                    <h3 style="font-size: 1.125rem; font-weight: 600; color: #e2e8f0; margin-bottom: 0.5rem;">
                        ${achievement.name}
                    </h3>
                    <p style="color: #94a3b8; font-size: 0.875rem; margin-bottom: 0.75rem;">
                        ${achievement.description}
                    </p>
                    ${achievement.unlocked ? `
                        <div style="color: #22c55e; font-weight: 600;">
                            Разблокировано!
                        </div>
                    ` : `
                        <div class="progress-bar" style="margin-top: 0.75rem;">
                            <div class="progress-fill" style="width: ${achievement.progress || 0}%;"></div>
                        </div>
                    `}
                </div>
            `).join('');
        }
        
        function renderTasksPage() {
            return `
                <div style="min-height: 100vh; padding: 2rem;">
                    <div style="max-width: 1400px; margin: 0 auto;">
                        ${renderHeader()}
                        
                        <div class="glass" style="padding: 2rem; border-radius: 1rem;">
                            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; flex-wrap: wrap; gap: 1rem;">
                                <h1 style="font-size: 2rem; font-weight: 700; color: #60a5fa;">
                                    📋 Управление задачами
                                </h1>
                                <button class="btn-primary" onclick="openModal('createTaskModal')">
                                    ➕ Создать задачу
                                </button>
                            </div>
                            
                            <div style="margin-bottom: 2rem;">
                                <div style="display: flex; gap: 1rem; flex-wrap: wrap;">
                                    <button class="tab-button active" onclick="filterTasks('all')">
                                        Все задачи
                                    </button>
                                    <button class="tab-button" onclick="filterTasks('active')">
                                        Активные
                                    </button>
                                    <button class="tab-button" onclick="filterTasks('completed')">
                                        Выполненные
                                    </button>
                                    <button class="tab-button" onclick="filterTasks('high-priority')">
                                        Высокий приоритет
                                    </button>
                                </div>
                            </div>
                            
                            <div class="scrollbar-thin" style="max-height: 800px; overflow-y: auto;">
                                ${renderTaskList(state.tasks)}
                            </div>
                        </div>
                    </div>
                </div>
                
                ${renderCreateTaskModal()}
            `;
        }
        
        function renderHabitsPage() {
            return `
                <div style="min-height: 100vh; padding: 2rem;">
                    <div style="max-width: 1400px; margin: 0 auto;">
                        ${renderHeader()}
                        
                        <div class="glass" style="padding: 2rem; border-radius: 1rem;">
                            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; flex-wrap: wrap; gap: 1rem;">
                                <h1 style="font-size: 2rem; font-weight: 700; color: #60a5fa;">
                                    🎯 Мои привычки
                                </h1>
                                <button class="btn-primary" onclick="openModal('createHabitModal')">
                                    ➕ Создать привычку
                                </button>
                            </div>
                            
                            <div class="grid-auto">
                                ${renderHabitList(state.habits)}
                            </div>
                        </div>
                    </div>
                </div>
                
                ${renderCreateHabitModal()}
            `;
        }
        
        function renderShopPage() {
            const shopItems = state.shopItems || [];
            
            return `
                <div style="min-height: 100vh; padding: 2rem;">
                    <div style="max-width: 1400px; margin: 0 auto;">
                        ${renderHeader()}
                        
                        <div class="glass" style="padding: 2rem; border-radius: 1rem;">
                            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; flex-wrap: wrap; gap: 1rem;">
                                <h1 style="font-size: 2rem; font-weight: 700; color: #60a5fa;">
                                    🛒 Магазин
                                </h1>
                                <button class="btn-secondary" onclick="navigate('inventory')">
                                    🎒 Инвентарь
                                </button>
                            </div>
                            
                            <div class="grid-4">
                                ${shopItems.map(item => `
                                    <div class="shop-item">
                                        <div style="font-size: 3rem; margin-bottom: 1rem;">
                                            ${getItemEmoji(item.type)}
                                        </div>
                                        <h3 style="font-size: 1.125rem; font-weight: 600; color: #e2e8f0; margin-bottom: 0.5rem;">
                                            ${item.name}
                                        </h3>
                                        <p style="color: #94a3b8; font-size: 0.875rem; margin-bottom: 1rem;">
                                            ${item.description || ''}
                                        </p>
                                        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem;">
                                            <span class="badge badge-${getRarityColor(item.rarity)}">
                                                ${item.rarity}
                                            </span>
                                            <span style="font-weight: 700; color: #facc15;">
                                                ${item.coinPrice ? `🪙 ${item.coinPrice}` : `💎 ${item.gemPrice}`}
                                            </span>
                                        </div>
                                        <button class="btn-primary" style="width: 100%; font-size: 0.875rem;"
                                                onclick="purchaseItem(${item.id}, '${item.coinPrice ? 'COINS' : 'GEMS'}')">
                                            Купить
                                        </button>
                                    </div>
                                `).join('')}
                            </div>
                        </div>
                    </div>
                </div>
            `;
        }
        
        function renderInventoryPage() {
            const inventory = state.inventory || [];
            
            return `
                <div style="min-height: 100vh; padding: 2rem;">
                    <div style="max-width: 1400px; margin: 0 auto;">
                        ${renderHeader()}
                        
                        <div class="glass" style="padding: 2rem; border-radius: 1rem;">
                            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; flex-wrap: wrap; gap: 1rem;">
                                <h1 style="font-size: 2rem; font-weight: 700; color: #60a5fa;">
                                    🎒 Инвентарь
                                </h1>
                                <button class="btn-secondary" onclick="navigate('shop')">
                                    🛒 Магазин
                                </button>
                            </div>
                            
                            <div style="display: flex; flex-direction: column; gap: 0.75rem;">
                                ${inventory.map(item => `
                                    <div class="inventory-item ${item.equipped ? 'equipped' : ''}">
                                        <div style="font-size: 2rem;">
                                            ${getItemEmoji(item.type)}
                                        </div>
                                        <div style="flex: 1;">
                                            <h3 style="font-size: 1.125rem; font-weight: 600; color: #e2e8f0;">
                                                ${item.name}
                                            </h3>
                                            <p style="color: #94a3b8; font-size: 0.875rem;">
                                                ${item.description || ''}
                                            </p>
                                        </div>
                                        <span class="badge badge-${getRarityColor(item.rarity)}">
                                            ${item.rarity}
                                        </span>
                                        ${item.equipped ? `
                                            <button class="btn-secondary" style="font-size: 0.875rem;"
                                                    onclick="unequipItem('${item.itemCode}')">
                                                Снять
                                            </button>
                                        ` : `
                                            <button class="btn-primary" style="font-size: 0.875rem;"
                                                    onclick="equipItem('${item.itemCode}')">
                                                Экипировать
                                            </button>
                                        `}
                                    </div>
                                `).join('')}
                            </div>
                        </div>
                    </div>
                </div>
            `;
        }
        
        function renderAchievementsPage() {
            return `
                <div style="min-height: 100vh; padding: 2rem;">
                    <div style="max-width: 1400px; margin: 0 auto;">
                        ${renderHeader()}
                        
                        <div class="glass" style="padding: 2rem; border-radius: 1rem;">
                            <h1 style="font-size: 2rem; font-weight: 700; color: #60a5fa; margin-bottom: 2rem;">
                                🏆 Достижения
                            </h1>
                            
                            <div class="grid-4">
                                ${renderAchievementsList(state.achievements)}
                            </div>
                        </div>
                    </div>
                </div>
            `;
        }
        
        function renderPomodoroModal() {
            if (!state.pomodoroActive) return '';
            
            return `
                <div class="modal-overlay active" id="pomodoroModal">
                    <div class="modal" style="max-width: 500px; text-align: center;">
                        <h2 style="font-size: 1.5rem; font-weight: 700; color: #60a5fa; margin-bottom: 1rem;">
                            🍅 Pomodoro Timer
                        </h2>
                        
                        ${state.selectedTask ? `
                            <p style="color: #94a3b8; margin-bottom: 1.5rem;">
                                ${state.selectedTask.title}
                            </p>
                        ` : ''}
                        
                        <div class="pomodoro-timer" style="margin-bottom: 2rem;">
                            ${formatTime(state.pomodoroTime)}
                        </div>
                        
                        <div class="progress-bar" style="margin-bottom: 2rem; height: 1rem;">
                            <div class="progress-fill" style="width: ${((1500 - state.pomodoroTime) / 1500) * 100}%;"></div>
                        </div>
                        
                        <div style="display: flex; gap: 1rem; justify-content: center;">
                            <button class="btn-secondary" onclick="cancelPomodoro()">
                                Отменить
                            </button>
                        </div>
                    </div>
                </div>
            `;
        }
        
        function renderCreateTaskModal() {
            return `
                <div class="modal-overlay" id="createTaskModal">
                    <div class="modal">
                        <h2 style="font-size: 1.5rem; font-weight: 700; color: #60a5fa; margin-bottom: 1.5rem;">
                            Создать новую задачу
                        </h2>
                        
                        <div style="margin-bottom: 1rem;">
                            <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                Название *
                            </label>
                            <input type="text" id="taskTitle" class="input-field" placeholder="Введите название задачи">
                        </div>
                        
                        <div style="margin-bottom: 1rem;">
                            <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                Описание
                            </label>
                            <textarea id="taskDescription" class="input-field" rows="3" placeholder="Описание задачи"></textarea>
                        </div>
                        
                        <div class="grid-2" style="margin-bottom: 1rem;">
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Приоритет
                                </label>
                                <select id="taskPriority" class="input-field">
                                    <option value="LOW">Низкий</option>
                                    <option value="MEDIUM" selected>Средний</option>
                                    <option value="HIGH">Высокий</option>
                                    <option value="CRITICAL">Критический</option>
                                </select>
                            </div>
                            
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Категория
                                </label>
                                <select id="taskCategory" class="input-field">
                                    <option value="WORK">Работа</option>
                                    <option value="STUDY">Учеба</option>
                                    <option value="HEALTH">Здоровье</option>
                                </select>
                            </div>
                        </div>
                        
                        <div class="grid-2" style="margin-bottom: 1rem;">
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Дедлайн
                                </label>
                                <input type="date" id="taskDueDate" class="input-field">
                            </div>
                            
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Время (минуты)
                                </label>
                                <input type="number" id="taskMinutes" class="input-field" placeholder="60" value="60">
                            </div>
                        </div>
                        
                        <div class="grid-2" style="margin-bottom: 1.5rem;">
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Награда (монеты)
                                </label>
                                <input type="number" id="taskCoins" class="input-field" placeholder="10" value="10">
                            </div>
                            
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Теги
                                </label>
                                <input type="text" id="taskTags" class="input-field" placeholder="работа, важное">
                            </div>
                        </div>
                        
                        <div style="display: flex; gap: 1rem;">
                            <button class="btn-primary" style="flex: 1;" onclick="handleCreateTask()">
                                Создать
                            </button>
                            <button class="btn-secondary" style="flex: 1;" onclick="closeModal('createTaskModal')">
                                Отмена
                            </button>
                        </div>
                    </div>
                </div>
            `;
        }
        
        function renderCreateHabitModal() {
            return `
                <div class="modal-overlay" id="createHabitModal">
                    <div class="modal">
                        <h2 style="font-size: 1.5rem; font-weight: 700; color: #60a5fa; margin-bottom: 1.5rem;">
                            Создать новую привычку
                        </h2>
                        
                        <div style="margin-bottom: 1rem;">
                            <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                Название *
                            </label>
                            <input type="text" id="habitTitle" class="input-field" placeholder="Название привычки">
                        </div>
                        
                        <div style="margin-bottom: 1rem;">
                            <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                Описание
                            </label>
                            <textarea id="habitDescription" class="input-field" rows="3" placeholder="Описание привычки"></textarea>
                        </div>
                        
                        <div class="grid-2" style="margin-bottom: 1rem;">
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Категория
                                </label>
                                <select id="habitCategory" class="input-field">
                                    <option value="HEALTH">Здоровье</option>
                                    <option value="FITNESS">Фитнес</option>
                                    <option value="STUDY">Учеба</option>
                                </select>
                            </div>
                            
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Частота
                                </label>
                                <select id="habitFrequency" class="input-field">
                                    <option value="DAILY" selected>Ежедневно</option>
                                    <option value="WEEKLY">Еженедельно</option>
                                    <option value="MONTHLY">Ежемесячно</option>
                                </select>
                            </div>
                        </div>
                        
                        <div class="grid-2" style="margin-bottom: 1rem;">
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Сложность
                                </label>
                                <select id="habitDifficulty" class="input-field">
                                    <option value="EASY">Легко</option>
                                    <option value="MEDIUM" selected>Средне</option>
                                    <option value="HARD">Сложно</option>
                                    <option value="EXTREME">Очень сложно</option>
                                </select>
                            </div>
                            
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Цель (раз)
                                </label>
                                <input type="number" id="habitTarget" class="input-field" value="1">
                            </div>
                        </div>
                        
                        <div class="grid-2" style="margin-bottom: 1.5rem;">
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Награда (XP)
                                </label>
                                <input type="number" id="habitXp" class="input-field" value="10">
                            </div>
                            
                            <div>
                                <label style="display: block; margin-bottom: 0.5rem; color: #cbd5e1; font-weight: 600;">
                                    Награда (монеты)
                                </label>
                                <input type="number" id="habitCoins" class="input-field" value="5">
                            </div>
                        </div>
                        
                        <div style="display: flex; gap: 1rem;">
                            <button class="btn-primary" style="flex: 1;" onclick="handleCreateHabit()">
                                Создать
                            </button>
                            <button class="btn-secondary" style="flex: 1;" onclick="closeModal('createHabitModal')">
                                Отмена
                            </button>
                        </div>
                    </div>
                </div>
            `;
        }
        
        function render() {
            const app = document.getElementById('app');
            let content = '';
            
            if (!state.token) {
                content = renderLoginPage();
            } else if (state.currentView === 'dashboard') {
                content = renderDashboard();
            } else if (state.currentView === 'tasks') {
                content = renderTasksPage();
            } else if (state.currentView === 'habits') {
                content = renderHabitsPage();
            } else if (state.currentView === 'shop') {
                content = renderShopPage();
            } else if (state.currentView === 'inventory') {
                content = renderInventoryPage();
            } else if (state.currentView === 'achievements') {
                content = renderAchievementsPage();
            }
            
            content += renderPomodoroModal();
            
            app.innerHTML = content;
        }
        
        function showLoginForm() {
            document.getElementById('loginForm').style.display = 'block';
            document.getElementById('registerForm').style.display = 'none';
        }
        
        function showRegisterForm() {
            document.getElementById('loginForm').style.display = 'none';
            document.getElementById('registerForm').style.display = 'block';
        }
        
        function handleLogin() {
            const username = document.getElementById('loginUsername').value;
            const password = document.getElementById('loginPassword').value;
            
            if (!username || !password) {
                showNotification('Заполните все поля', 'error');
                return;
            }
            
            login(username, password);
        }
        
        function handleRegister() {
            const username = document.getElementById('regUsername').value;
            const email = document.getElementById('regEmail').value;
            const password = document.getElementById('regPassword').value;
            const fullName = document.getElementById('regFullName').value;
            
            if (!username || !email || !password) {
                showNotification('Заполните обязательные поля', 'error');
                return;
            }
            
            if (password.length < 6) {
                showNotification('Пароль должен быть не менее 6 символов', 'error');
                return;
            }
            
            register(username, email, password, fullName);
        }
        
        function handleCreateTask() {
            const title = document.getElementById('taskTitle').value;
            const description = document.getElementById('taskDescription').value;
            const priority = document.getElementById('taskPriority').value;
            const category = document.getElementById('taskCategory').value;
            const dueDate = document.getElementById('taskDueDate').value;
            const estimatedMinutes = parseInt(document.getElementById('taskMinutes').value) || 60;
            const coinReward = parseInt(document.getElementById('taskCoins').value) || 10;
            const tags = document.getElementById('taskTags').value.split(',').map(t => t.trim()).filter(t => t);
            
            if (!title) {
                showNotification('Введите название задачи', 'error');
                return;
            }
            
            const taskData = {
                title,
                description,
                priority,
                category,
                dueDate: dueDate || null,
                coinReward,
                estimatedMinutes,
                tags
            };
            
            createTask(taskData);
            closeModal('createTaskModal');
        }
        
        function handleCreateHabit() {
            const title = document.getElementById('habitTitle').value;
            const description = document.getElementById('habitDescription').value;
            const category = document.getElementById('habitCategory').value;
            const frequency = document.getElementById('habitFrequency').value;
            const difficulty = document.getElementById('habitDifficulty').value;
            const targetCount = parseInt(document.getElementById('habitTarget').value) || 1;
            const rewardXp = parseInt(document.getElementById('habitXp').value) || 10;
            const rewardCoins = parseInt(document.getElementById('habitCoins').value) || 5;
            
            if (!title) {
                showNotification('Введите название привычки', 'error');
                return;
            }
            
            const habitData = {
                title,
                description,
                category,
                frequency,
                difficulty,
                targetCount,
                rewardXp,
                rewardCoins,
                startDate: new Date().toISOString().split('T')[0]
            };
            
            createHabit(habitData);
            closeModal('createHabitModal');
        }
        
        function handleTaskClick(taskId) {
            console.log('Task clicked:', taskId);
        }
        
        function filterTasks(filter) {
            const buttons = document.querySelectorAll('.tab-button');
            buttons.forEach(btn => btn.classList.remove('active'));
            event.target.classList.add('active');
            
            if (filter === 'all') {
                render();
            } else if (filter === 'active') {
                state.tasks = state.tasks.filter(t => !t.completed);
                render();
                loadTasks();
            } else if (filter === 'completed') {
                state.tasks = state.tasks.filter(t => t.completed);
                render();
                loadTasks();
            } else if (filter === 'high-priority') {
                state.tasks = state.tasks.filter(t => t.priority === 'HIGH' || t.priority === 'CRITICAL');
                render();
                loadTasks();
            }
        }
        
        function getPriorityColor(priority) {
            const colors = {
                LOW: 'success',
                MEDIUM: 'warning',
                HIGH: 'warning',
                CRITICAL: 'danger'
            };
            return colors[priority] || 'primary';
        }
        
        function getDifficultyColor(difficulty) {
            const colors = {
                EASY: 'success',
                MEDIUM: 'warning',
                HARD: 'warning',
                EXTREME: 'danger'
            };
            return colors[difficulty] || 'primary';
        }
        
        function getRarityColor(rarity) {
            const colors = {
                COMMON: 'primary',
                UNCOMMON: 'success',
                RARE: 'primary',
                EPIC: 'warning',
                LEGENDARY: 'warning'
            };
            return colors[rarity] || 'primary';
        }
        
        function getItemEmoji(type) {
            const emojis = {
                WEAPON: '⚔️',
                ARMOR: '🛡️',
                HELMET: '⛑️',
                ACCESSORY: '💍',
                CONSUMABLE: '🧪',
                PET: '🐉'
            };
            return emojis[type] || '📦';
        }
        
        function formatDate(dateString) {
            const date = new Date(dateString);
            return date.toLocaleDateString('ru-RU', { day: '2-digit', month: '2-digit', year: 'numeric' });
        }
        
        if (state.token) {
            navigate('dashboard');
        } else {
            render();
        }
        
        document.addEventListener('click', (e) => {
            if (e.target.classList.contains('modal-overlay')) {
                e.target.classList.remove('active');
            }
        });
    </script>
    <script src="background.js"></script>
</body>
</html>