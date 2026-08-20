(() => {
	'use strict';

	const ready = (callback) => {
		if (document.readyState === 'loading') {
			document.addEventListener('DOMContentLoaded', callback);
		} else {
			callback();
		}
	};

	const loadSweetAlert = () => {
		if (window.Swal) {
			return Promise.resolve();
		}
		return new Promise((resolve) => {
			const script = document.createElement('script');
			script.src = 'https://cdn.jsdelivr.net/npm/sweetalert2@11';
			script.onload = resolve;
			script.onerror = resolve;
			document.head.appendChild(script);
		});
	};

	const popup = (options) => {
		if (window.Swal) {
			return Swal.fire({
				confirmButtonColor: '#049dd9',
				...options
			});
		}
		if (options.text) {
			window.alert(options.text);
		}
		return Promise.resolve({ isConfirmed: true });
	};

	const showPageMessage = () => {
		const params = new URLSearchParams(window.location.search);
		const messages = [
			['loginSuccess', 'success', 'Login successful', 'Welcome back to your dashboard.'],
			['logout', 'success', 'Logout successful', 'You have been signed out safely.'],
			['expired', 'warning', 'Session expired', 'Please sign in again to continue.'],
			['error', 'error', 'Invalid credentials', 'Invalid username or password.']
		];
		const queryMessage = messages.find(([key]) => params.has(key));
		const success = document.querySelector('meta[name="hms-success"]')?.content?.trim();
		const error = document.querySelector('meta[name="hms-error"]')?.content?.trim();
		const legacyPopup = Array.from(document.scripts)
			.some((script) => script.textContent.includes('Swal.fire'));

		if (queryMessage) {
			popup({ icon: queryMessage[1], title: queryMessage[2], text: queryMessage[3] });
		} else if (error && !legacyPopup) {
			popup({ icon: 'error', title: 'Unable to continue', text: error });
		} else if (success && !legacyPopup) {
			popup({ icon: 'success', title: 'Success', text: success });
		}
	};

	const enhanceForms = () => {
		document.querySelectorAll('form[method="post"], form[method="POST"]').forEach((form) => {
			if (form.classList.contains('hms-confirm-delete') || form.classList.contains('hms-confirm-cancel')) return;
			form.classList.add('needs-validation');
			form.noValidate = true;
			form.querySelectorAll('input[type="number"]:not([min])').forEach((input) => {
				input.min = input.name === 'age' ? '1' : '0';
				if (input.name === 'age') input.max = '120';
			});
			form.querySelectorAll('input[type="date"][name="appointmentDate"], input[type="date"][id="appointmentDate"]')
				.forEach((input) => input.min = new Date().toISOString().slice(0, 10));

			form.querySelectorAll('input[required], select[required], textarea[required]').forEach((control) => {
				const label = control.id
					? form.querySelector(`label[for="${CSS.escape(control.id)}"]`)
					: control.closest('.mb-3, .mb-4')?.querySelector('label');
				if (label && !label.querySelector('.hms-required')) {
					label.insertAdjacentHTML('beforeend', '<span class="hms-required" aria-hidden="true">*</span>');
				}
				if (!control.placeholder && label && control.tagName !== 'SELECT') {
					control.placeholder = `Enter ${label.textContent.replace('*', '').trim().toLowerCase()}`;
				}
				if (!control.parentElement.querySelector('.hms-field-error')) {
					const error = document.createElement('div');
					error.className = 'hms-field-error';
					error.textContent = 'This field is required.';
					control.insertAdjacentElement('afterend', error);
				}
			});

			form.addEventListener('submit', (event) => {
				const password = form.querySelector('[name="password"]');
				const confirmPassword = form.querySelector('[name="confirmpassword"]');
				if (password && confirmPassword && password.value !== confirmPassword.value) {
					event.preventDefault();
					confirmPassword.setCustomValidity('Passwords do not match');
					form.classList.add('was-validated');
					popup({ icon: 'error', title: 'Validation error', text: 'Passwords do not match.' });
					return;
				}
				if (!form.checkValidity()) {
					event.preventDefault();
					event.stopPropagation();
					form.classList.add('was-validated');
					popup({ icon: 'warning', title: 'Validation error', text: 'Please complete all required fields.' });
					return;
				}

				const submit = form.querySelector('button[type="submit"], input[type="submit"]');
				if (submit?.dataset.submitting === 'true') {
					event.preventDefault();
					return;
				}
				if (submit) {
					submit.dataset.submitting = 'true';
					submit.disabled = true;
					if (submit.tagName === 'BUTTON') {
						submit.dataset.originalHtml = submit.innerHTML;
						submit.innerHTML = '<span class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>Processing...';
					}
				}
			});
		});
	};

	const enhanceDeleteLinks = () => {
		document.querySelectorAll('a[href*="/delete"], a[href*="delete"]').forEach((link) => {
			if (!link.querySelector('i')) {
				link.insertAdjacentHTML('afterbegin', '<i class="fas fa-trash-alt me-1"></i>');
			}
		});
		document.querySelectorAll('a[href*="/edit"], a[href*="edit"]').forEach((link) => {
			if (!link.querySelector('i')) {
				link.insertAdjacentHTML('afterbegin', '<i class="fas fa-edit me-1"></i>');
			}
		});
		document.addEventListener('click', (event) => {
			const link = event.target.closest('a[href*="/delete"], a[href*="delete"]');
			if (!link) {
				return;
			}
			event.preventDefault();
			event.stopImmediatePropagation();
			popup({
				icon: 'warning',
				title: 'Confirm deletion',
				text: 'This record will be permanently deleted.',
				showCancelButton: true,
				confirmButtonText: 'Yes, delete',
				confirmButtonColor: '#dc3545'
			}).then((result) => {
				if (result.isConfirmed) {
					window.location.assign(link.href);
				}
			});
		}, true);
	};

	const enhanceDestructiveForms = () => {
		document.querySelectorAll('form.hms-confirm-delete, form.hms-confirm-cancel').forEach((form) => {
			form.addEventListener('submit', (event) => {
				if (form.dataset.confirmed === 'true') return;
				event.preventDefault();
				const deleting = form.classList.contains('hms-confirm-delete');
				popup({
					icon: 'warning',
					title: deleting ? 'Confirm deletion' : 'Cancel appointment?',
					text: deleting ? 'This record will be permanently deleted.' : 'The appointment will be marked Cancelled.',
					showCancelButton: true,
					confirmButtonText: deleting ? 'Yes, delete' : 'Yes, cancel',
					confirmButtonColor: '#dc3545'
				}).then((result) => {
					if (result.isConfirmed) {
						form.dataset.confirmed = 'true';
						form.requestSubmit();
					}
				});
			});
		});
	};

	const enhanceLogout = () => {
		document.addEventListener('click', (event) => {
			const link = event.target.closest('a[href$="/logout"]');
			if (!link) {
				return;
			}
			event.preventDefault();
			popup({
				icon: 'question',
				title: 'Sign out?',
				text: 'Are you sure you want to end your session?',
				showCancelButton: true,
				confirmButtonText: 'Logout'
			}).then((result) => {
				if (result.isConfirmed) {
					window.location.assign(link.href);
				}
			});
		});
	};

	const enhanceTables = () => {
		document.querySelectorAll('table').forEach((table, tableIndex) => {
			if (table.dataset.enhanced === 'true') {
				return;
			}
			table.dataset.enhanced = 'true';
			const body = table.tBodies[0];
			if (!body) {
				return;
			}

			let container = table.closest('.table-responsive');
			if (!container) {
				container = document.createElement('div');
				table.parentNode.insertBefore(container, table);
				container.appendChild(table);
			}
			container.classList.add('table-responsive', 'hms-table-container');

			const toolbar = document.createElement('div');
			toolbar.className = 'hms-table-toolbar';
			toolbar.innerHTML = `<input class="hms-table-search" type="search" aria-label="Search table"
				placeholder="Search records..."><small class="text-muted hms-result-count"></small>`;
			container.insertAdjacentElement('beforebegin', toolbar);

			const pagination = document.createElement('div');
			pagination.className = 'hms-pagination';
			container.insertAdjacentElement('afterend', pagination);

			const originalRows = Array.from(body.rows);
			const statusIndex = Array.from(table.tHead?.rows[0]?.cells || [])
				.findIndex((cell) => cell.textContent.trim().toLowerCase() === 'status');
			if (statusIndex >= 0) {
				originalRows.forEach((row) => {
					const cell = row.cells[statusIndex];
					if (!cell || cell.querySelector('.status-badge')) return;
					const value = cell.textContent.trim();
					const normalized = value.toLowerCase();
					const tone = /complete|paid|approved|active|success/.test(normalized) ? 'success'
						: /pending|scheduled|waiting/.test(normalized) ? 'warning'
						: /cancel|reject|failed|unpaid/.test(normalized) ? 'danger' : 'neutral';
					cell.innerHTML = `<span class="status-badge status-${tone}">${value}</span>`;
				});
			}

			const pageSize = 8;
			let currentPage = 1;
			let filteredRows = originalRows;
			const render = () => {
				originalRows.forEach((row) => row.hidden = true);
				body.querySelector('.hms-empty-row')?.remove();
				const pageCount = Math.max(1, Math.ceil(filteredRows.length / pageSize));
				currentPage = Math.min(currentPage, pageCount);
				filteredRows.slice((currentPage - 1) * pageSize, currentPage * pageSize)
					.forEach((row) => row.hidden = false);
				if (!filteredRows.length) {
					const row = body.insertRow();
					row.className = 'hms-empty-row';
					const cell = row.insertCell();
					cell.colSpan = table.tHead?.rows[0]?.cells.length || 1;
					cell.className = 'hms-empty-state';
					cell.innerHTML = '<i class="far fa-folder-open"></i>No records found';
				}
				toolbar.querySelector('.hms-result-count').textContent = `${filteredRows.length} record(s)`;
				pagination.innerHTML = `
					<button class="btn btn-sm btn-outline-primary" ${currentPage === 1 ? 'disabled' : ''}>Previous</button>
					<span class="small text-muted">Page ${currentPage} of ${pageCount}</span>
					<button class="btn btn-sm btn-outline-primary" ${currentPage === pageCount ? 'disabled' : ''}>Next</button>`;
				const buttons = pagination.querySelectorAll('button');
				buttons[0].onclick = () => { currentPage -= 1; render(); };
				buttons[1].onclick = () => { currentPage += 1; render(); };
			};

			toolbar.querySelector('input').addEventListener('input', (event) => {
				const query = event.target.value.trim().toLowerCase();
				filteredRows = originalRows.filter((row) => row.textContent.toLowerCase().includes(query));
				currentPage = 1;
				render();
			});
			render();
		});
	};

	const enhanceDashboard = () => {
		const iconMap = {
			'appointment': 'far fa-calendar-check',
			'patient registration': 'fas fa-user-injured',
			'doctor registration': 'fas fa-user-md',
			'prescription registration': 'fas fa-prescription',
			'payment bill': 'fas fa-file-invoice-dollar',
			'medical history': 'fas fa-notes-medical',
			'book appointment': 'far fa-calendar-plus',
			'my appointments': 'far fa-calendar-check',
			'my medical history': 'fas fa-notes-medical'
		};
		document.querySelectorAll('.hms-module-card .card-body').forEach((body) => {
			const heading = body.querySelector('h4:not([style*="display: none"]), h5:not([style*="display: none"])');
			if (!heading || body.querySelector('.hms-module-icon')) return;
			const key = heading.textContent.trim().toLowerCase();
			const icon = iconMap[key] || 'fas fa-hospital';
			heading.insertAdjacentHTML('beforebegin', `<span class="hms-module-icon"><i class="${icon}"></i></span>`);
		});
		document.querySelectorAll('.hms-counter').forEach((counter) => {
			const target = Number(counter.dataset.count || counter.textContent) || 0;
			const start = performance.now();
			const duration = 700;
			const animate = (time) => {
				const progress = Math.min((time - start) / duration, 1);
				counter.textContent = Math.floor(target * progress).toLocaleString();
				if (progress < 1) requestAnimationFrame(animate);
			};
			requestAnimationFrame(animate);
		});
	};

	const markActiveNavigation = () => {
		const path = window.location.pathname.replace(/\/$/, '') || '/';
		document.querySelectorAll('.navbar-nav a[href]').forEach((link) => {
			const linkPath = new URL(link.href, window.location.origin).pathname.replace(/\/$/, '') || '/';
			link.classList.toggle('active', linkPath === path);
		});
	};

	const showNavbarIdentity = () => {
		if (document.querySelector('.hms-user-chip')) {
			return;
		}
		const username = document.querySelector('meta[name="hms-username"]')?.content?.trim();
		const role = document.querySelector('meta[name="hms-role"]')?.content?.trim();
		const navbar = document.querySelector('.navbar .collapse');
		const logout = navbar?.querySelector('a[href$="/logout"]');
		if (!username || !navbar || !logout) {
			return;
		}
		const chip = document.createElement('div');
		chip.className = 'hms-user-chip';
		chip.innerHTML = `<i class="fas fa-user-circle text-primary"></i>
			<span><strong>${username}</strong><small>${role}</small></span>`;
		navbar.insertBefore(chip, logout);
	};

	ready(async () => {
		enhanceForms();
		enhanceDeleteLinks();
		enhanceDestructiveForms();
		enhanceLogout();
		enhanceTables();
		enhanceDashboard();
		markActiveNavigation();
		showNavbarIdentity();
		await loadSweetAlert();
		showPageMessage();
	});
})();
