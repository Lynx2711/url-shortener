document.getElementById('shortenForm').addEventListener('submit', async function (e) {
    e.preventDefault();

    const originalUrl = document.getElementById('originalUrl').value;
    const alias = document.getElementById('alias').value;
    const resultBox = document.getElementById('resultBox');
    const shortUrlLink = document.getElementById('shortUrlLink');
    const errorAlert = document.getElementById('errorAlert');
    const shortenBtn = document.getElementById('shortenBtn');

    // Reset UI
    resultBox.style.display = 'none';
    errorAlert.classList.add('d-none');
    shortenBtn.disabled = true;
    shortenBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Shortening...';

    try {
        const token = localStorage.getItem('token');
        const headers = {
            'Content-Type': 'application/json'
        };

        if (token) {
            headers['Authorization'] = 'Bearer ' + token;
        }

        const response = await fetch('/api/urls', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify({
                originalUrl: originalUrl,
                alias: alias
            })
        });

        if (!response.ok) {
            const error = await response.text();
            // Try to parse JSON error if possible
            try {
                const jsonError = JSON.parse(error);
                throw new Error(jsonError.message || Object.values(jsonError).join(', '));
            } catch (e) {
                throw new Error(error || 'Failed to shorten URL');
            }
        }

        const data = await response.json();
        shortUrlLink.href = data.shortUrl;
        shortUrlLink.innerText = data.shortUrl;
        resultBox.style.display = 'block';

    } catch (error) {
        errorAlert.innerText = error.message;
        errorAlert.classList.remove('d-none');
    } finally {
        shortenBtn.disabled = false;
        shortenBtn.innerText = 'Shorten';
    }
});

function copyToClipboard() {
    const shortUrl = document.getElementById('shortUrlLink').innerText;
    navigator.clipboard.writeText(shortUrl).then(() => {
        const copyBtn = document.querySelector('.result-box button');
        const originalText = copyBtn.innerHTML;
        copyBtn.innerHTML = '<i class="fas fa-check"></i> Copied!';
        setTimeout(() => {
            copyBtn.innerHTML = originalText;
        }, 2000);
    });
}
