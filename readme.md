SISTEMA DE NOTIFICACIÓN DE PAGOS EN TIEMPO REAL

## Architecture
- APP_Android: Kotlin, NotificationListenerService  
- Backend: Firebase Cloud Functions
- Database: SQLiteDatabase + Firebase
- Messaging: Firebase Cloud Messaging (FCM)

## Features
- Reenvío de notificaciones bancarias en tiempo real (Yape, BCP, BBVA, Interbank)
- Sistema multicliente para notificaciones
- Procesamiento asíncrono con Corrutines y Semaphores
- Persistencia local y en la nube