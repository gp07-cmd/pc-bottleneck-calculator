document.addEventListener('DOMContentLoaded', () => {
    const cpuInput = document.getElementById('cpu-input');
    const gpuInput = document.getElementById('gpu-input');
    const cpuList = document.getElementById('cpu-datalist');
    const gpuList = document.getElementById('gpu-datalist');
    
    const needle = document.getElementById('needle');
    const digitalReadout = document.getElementById('percentage-text');
    const statusLight = document.getElementById('status-light');
    const bottleneckType = document.getElementById('bottleneck-type');
    const bottleneckMessage = document.getElementById('bottleneck-message');
    const recommendationContainer = document.getElementById('recommendation-container');
    const clearBtn = document.getElementById('clear-btn');

    // Keep track of valid options to validate against
    let validCpus = new Set();
    let validGpus = new Set();

    // Fetch components
    fetch('/api/components')
        .then(response => response.json())
        .then(data => {
            populateDatalist(cpuList, data.cpus);
            populateDatalist(gpuList, data.gpus);
            
            data.cpus.forEach(c => validCpus.add(c));
            data.gpus.forEach(g => validGpus.add(g));
        })
        .catch(console.error);

    function populateDatalist(datalistElement, options) {
        datalistElement.innerHTML = '';
        options.forEach(option => {
            const opt = document.createElement('option');
            opt.value = option;
            datalistElement.appendChild(opt);
        });
    }

    function updateBottleneck() {
        const cpuVal = cpuInput.value.trim();
        const gpuVal = gpuInput.value.trim();

        // Only calculate if both inputs are valid components from our lists
        if (!cpuVal || !gpuVal || !validCpus.has(cpuVal) || !validGpus.has(gpuVal)) {
            return;
        }

        fetch(`/api/calculate?cpu=${encodeURIComponent(cpuVal)}&gpu=${encodeURIComponent(gpuVal)}`)
            .then(res => res.json())
            .then(data => {
                updateUI(data);
            })
            .catch(console.error);
    }

    function updateUI(data) {
        let percentage = data.bottleneckPercentage;
        // Clamp for UI mapping
        if (percentage > 100) percentage = 100;
        
        // Speedometer angle (from -120 to +120) over 100%
        const angle = -120 + ((percentage / 100) * 240);
        needle.style.transform = `translateX(-50%) rotate(${angle}deg)`;

        digitalReadout.textContent = data.bottleneckPercentage.toFixed(1) + '%';
        bottleneckType.textContent = data.bottleneckType;
        bottleneckMessage.textContent = data.message;
        
        recommendationContainer.innerHTML = '';
        if (data.recommendations && data.recommendations.length > 0) {
            const listTitle = document.createElement('h3');
            listTitle.textContent = "Recommended Upgrades:";
            listTitle.style.fontSize = "14px";
            listTitle.style.color = "#fff";
            listTitle.style.margin = "0 0 10px 0";
            recommendationContainer.appendChild(listTitle);

            data.recommendations.forEach(rec => {
                const card = document.createElement('div');
                card.className = 'recommendation-card';
                
                const title = document.createElement('div');
                title.className = 'recommendation-title';
                title.textContent = rec.componentName;
                card.appendChild(title);
                
                const linksDiv = document.createElement('div');
                linksDiv.className = 'store-links';
                
                rec.storeLinks.forEach(link => {
                    const a = document.createElement('a');
                    a.className = 'store-link';
                    a.href = link.searchUrl;
                    a.target = '_blank';
                    
                    let statusText = link.storeName + " (Check Stock)";
                    if (link.isScraped) {
                        if (link.available) {
                            a.classList.add('available');
                            statusText = link.storeName + " (In Stock)";
                        } else {
                            a.classList.add('unavailable');
                            statusText = link.storeName + " (Out of Stock)";
                        }
                    } else {
                        a.classList.add('simulated');
                    }
                    a.textContent = statusText;
                    linksDiv.appendChild(a);
                });
                
                card.appendChild(linksDiv);
                recommendationContainer.appendChild(card);
            });
        }

        statusLight.className = 'status-light'; // reset
        if (percentage < 10) {
            statusLight.classList.add('active-safe');
            digitalReadout.style.color = 'var(--safe-color)';
            digitalReadout.style.textShadow = '0 0 8px var(--safe-color)';
        } else if (percentage < 30) {
            statusLight.classList.add('active-warning');
            digitalReadout.style.color = 'var(--warning-color)';
            digitalReadout.style.textShadow = '0 0 8px var(--warning-color)';
        } else {
            statusLight.classList.add('active-danger');
            digitalReadout.style.color = 'var(--accent-color)';
            digitalReadout.style.textShadow = '0 0 8px var(--accent-color)';
        }
    }

    function resetUI() {
        cpuInput.value = '';
        gpuInput.value = '';
        needle.style.transform = `translateX(-50%) rotate(-120deg)`;
        digitalReadout.textContent = '0.0%';
        digitalReadout.style.color = 'var(--text-secondary)';
        digitalReadout.style.textShadow = 'none';
        bottleneckType.textContent = 'Awaiting Configuration';
        bottleneckMessage.textContent = 'Provide your system specifications above to analyze telemetry data.';
        recommendationContainer.innerHTML = '';
        statusLight.className = 'status-light';
    }

    clearBtn.addEventListener('click', resetUI);

    cpuInput.addEventListener('change', updateBottleneck);
    gpuInput.addEventListener('change', updateBottleneck);
    
    cpuInput.addEventListener('blur', updateBottleneck);
    gpuInput.addEventListener('blur', updateBottleneck);
});
