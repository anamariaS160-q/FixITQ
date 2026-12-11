// Cloud Functions para enviar notificaciones FCM (requiere plan Blaze de Firebase).
const { onDocumentCreated, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");
admin.initializeApp();

const CHANNEL = "fixitq_channel";

// Nueva incidencia -> avisa al personal de mantenimiento (tema "admins")
exports.notifyAdminsNewIncident = onDocumentCreated("incidents/{id}", async (event) => {
  const d = event.data.data();
  await admin.messaging().send({
    topic: "admins",
    notification: { title: "Nueva incidencia", body: `${d.category}: ${d.title}` },
    android: { notification: { channelId: CHANNEL } },
  });
});

// Cambio de estado -> avisa a quien reportó
exports.notifyReporterStatusChange = onDocumentUpdated("incidents/{id}", async (event) => {
  const before = event.data.before.data();
  const after = event.data.after.data();
  if (before.status === after.status) return;

  const user = await admin.firestore().doc(`users/${after.reporterId}`).get();
  const token = user.data() && user.data().fcmToken;
  if (!token) return;

  await admin.messaging().send({
    token,
    notification: {
      title: "Tu reporte cambió de estado",
      body: `"${after.title}" ahora está: ${after.status}`,
    },
    android: { notification: { channelId: CHANNEL } },
  });
});
