document.addEventListener('DOMContentLoaded', () => {
    fetchSystemData();

    document.getElementById('refresh-btn').addEventListener('click', () => {
        const btn = document.getElementById('refresh-btn');
        btn.textContent = 'Refreshing...';
        fetchSystemData().finally(() => {
            setTimeout(() => btn.textContent = 'Refresh Data', 500);
        });
    });
});

async function fetchSystemData() {
    try {
        const response = await fetch('/api/info');
        if (!response.ok) throw new Error('Network response was not ok');

        const data = await response.json();
        updateUI(data);
        setOnlineStatus(true);
    } catch (error) {
        console.error('Error fetching system data:', error);
        setOnlineStatus(false);
    }
}

function updateUI(data) {
    // Update Text Fields
    setText('os-name', data.os);
    setText('user-name', data.user);
    setText('java-version', data.javaVersion);
    setText('cpu-cores', data.cores);

    // Memory Logic
    const free = formatBytes(data.freeMemory);
    const total = formatBytes(data.totalMemory);

    setText('free-memory', free);
    setText('total-memory', total);

    // Calculate percentage for bar
    // Note: Java Runtime.totalMemory() isn't the total System RAM, but the JVM heap size.
    // We'll use (Total - Free) / Total for "Used"
    const usedBytes = data.totalMemory - data.freeMemory;
    const percentage = (usedBytes / data.totalMemory) * 100;

    document.getElementById('memory-bar').style.width = `${percentage}%`;
}

function setText(id, value) {
    const element = document.getElementById(id);
    if (element) element.textContent = value;
}

function setOnlineStatus(isOnline) {
    const indicator = document.getElementById('status-indicator');
    const dot = indicator.querySelector('.dot');

    if (isOnline) {
        indicator.innerHTML = '<span class="dot"></span> Online';
        indicator.classList.remove('offline');
        indicator.classList.add('online');
        indicator.style.color = 'var(--accent-green)';
        dot.style.backgroundColor = 'var(--accent-green)';
        dot.style.boxShadow = '0 0 8px var(--accent-green)';
    } else {
        indicator.innerHTML = '<span class="dot" style="background:red; box-shadow:0 0 8px red"></span> Offline';
        indicator.classList.remove('online');
        indicator.classList.add('offline');
        indicator.style.color = '#ef4444';
    }
}

function formatBytes(bytes, decimals = 2) {
    if (bytes === 0) return '0 Bytes';

    const k = 1024;
    const dm = decimals < 0 ? 0 : decimals;
    const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB', 'PB', 'EB', 'ZB', 'YB'];

    const i = Math.floor(Math.log(bytes) / Math.log(k));

    return parseFloat((bytes / Math.pow(k, i)).toFixed(dm)) + ' ' + sizes[i];
}
