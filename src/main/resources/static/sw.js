// Minimal service worker for Web Push. Registered from dashboard.html.
// This only needs to exist and handle the 'push' event - no caching/offline
// logic here, that's a separate concern if you want a full PWA later.

self.addEventListener('push', function (event) {
  const text = event.data ? event.data.text() : 'Time to solve a problem 👀';

  event.waitUntil(
    self.registration.showNotification('CodeStreak', {
      body: text,
      icon: '/img/icon-192.png',   // add this file if you want a real icon; browsers fall back gracefully if it's missing
      badge: '/img/icon-192.png',
      tag: 'codestreak-reminder'
    })
  );
});

self.addEventListener('notificationclick', function (event) {
  event.notification.close();
  event.waitUntil(clients.openWindow('/'));
});
