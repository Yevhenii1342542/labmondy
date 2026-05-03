const taskForm = document.getElementById('taskForm');
const statusForm = document.getElementById('statusForm');
const benchmarkMode = document.getElementById('benchmarkMode');
const benchmarkMethod = document.getElementById('benchmarkMethod');
const benchmarkFunction = document.getElementById('benchmarkFunction');
const startBenchmarkButton = document.getElementById('startBenchmark');
const refreshBenchmarkButton = document.getElementById('refreshBenchmark');
const benchmarkResult = document.getElementById('benchmarkResult');
const taskCreateResult = document.getElementById('taskCreateResult');
const taskStatusResult = document.getElementById('taskStatusResult');
const statusTaskId = document.getElementById('statusTaskId');

const baseUrl = window.location.origin;

taskForm.addEventListener('submit', async event => {
    event.preventDefault();
    taskCreateResult.textContent = 'Submitting...';
    const formData = new FormData(taskForm);
    const body = {
        start: parseFloat(formData.get('start')),
        end: parseFloat(formData.get('end')),
        steps: parseInt(formData.get('steps'), 10),
        method: formData.get('method'),
        mode: formData.get('mode'),
        function: formData.get('function')
    };

    try {
        const response = await fetch(`${baseUrl}/tasks`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.message || JSON.stringify(data));
        }
        taskCreateResult.textContent = `Task created: ${data.taskId}\nStatus: ${data.status}`;
        statusTaskId.value = data.taskId;
    } catch (error) {
        taskCreateResult.textContent = `Error: ${error.message}`;
    }
});

statusForm.addEventListener('submit', async event => {
    event.preventDefault();
    taskStatusResult.textContent = 'Loading status...';
    const taskId = statusTaskId.value.trim();
    if (!taskId) {
        taskStatusResult.textContent = 'Task ID is required.';
        return;
    }

    try {
        const response = await fetch(`${baseUrl}/tasks/${encodeURIComponent(taskId)}`);
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.message || JSON.stringify(data));
        }
        taskStatusResult.textContent = JSON.stringify(data, null, 2);
    } catch (error) {
        taskStatusResult.textContent = `Error: ${error.message}`;
    }
});

startBenchmarkButton.addEventListener('click', async () => {
    const mode = benchmarkMode.value;
    const method = benchmarkMethod.value;
    const func = benchmarkFunction.value;
    try {
        const response = await fetch(`${baseUrl}/benchmark/start?mode=${encodeURIComponent(mode)}&method=${encodeURIComponent(method)}&function=${encodeURIComponent(func)}`, {
            method: 'POST'
        });
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.message || JSON.stringify(data));
        }
        benchmarkResult.textContent = `Job started: ${data.jobId}\nStatus: ${data.status}`;
        refreshBenchmarkButton.disabled = false;
        refreshBenchmarkButton.dataset.jobId = data.jobId;
        pollBenchmarkStatus(data.jobId);
    } catch (error) {
        benchmarkResult.textContent = `Error: ${error.message}`;
    }
});

refreshBenchmarkButton.addEventListener('click', async () => {
    const jobId = refreshBenchmarkButton.dataset.jobId;
    if (!jobId) {
        benchmarkResult.textContent = 'No benchmark job found. Запустите benchmark сначала.';
        return;
    }
    await pollBenchmarkStatus(jobId);
});

async function pollBenchmarkStatus(jobId) {
    benchmarkResult.textContent = `Checking benchmark status for job ${jobId}...`;
    try {
        const response = await fetch(`${baseUrl}/benchmark/status/${encodeURIComponent(jobId)}`);
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.message || JSON.stringify(data));
        }
        if (data.status === 'DONE') {
            benchmarkResult.innerHTML = renderBenchmarkTable(data.result);
            refreshBenchmarkButton.disabled = true;
        } else if (data.status === 'FAILED') {
            benchmarkResult.textContent = `Benchmark failed: ${data.errorMessage}`;
            refreshBenchmarkButton.disabled = true;
        } else {
            benchmarkResult.textContent = `Job ${jobId} status: ${data.status}. Обновление через 5 секунд...`;
            refreshBenchmarkButton.disabled = false;
            setTimeout(() => pollBenchmarkStatus(jobId), 5000);
        }
    } catch (error) {
        benchmarkResult.textContent = `Error: ${error.message}`;
    }
}

function renderBenchmarkTable(entries) {
    if (!entries || entries.length === 0) {
        return 'No benchmark data available.';
    }

    let html = `
        <table>
            <thead>
                <tr>
                    <th>Mode</th>
                    <th>Workers</th>
                    <th>Times (ms)</th>
                    <th>Avg (ms)</th>
                    <th>S(N)</th>
                    <th>E(N)</th>
                </tr>
            </thead>
            <tbody>
    `;

    for (const entry of entries) {
        html += `
            <tr>
                <td>${entry.mode}</td>
                <td>${entry.workers}</td>
                <td>${entry.times.join(', ')}</td>
                <td>${entry.averageMillis.toFixed(1)}</td>
                <td>${entry.speedup.toFixed(2)}</td>
                <td>${entry.efficiency.toFixed(2)}</td>
            </tr>
        `;
    }

    html += `</tbody></table>`;
    return html;
}
