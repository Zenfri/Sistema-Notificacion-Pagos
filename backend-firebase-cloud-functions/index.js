/**
 * Import function triggers from their respective submodules:
 *
 * const {onCall} = require("firebase-functions/v2/https");
 * const {onDocumentWritten} = require("firebase-functions/v2/firestore");
 *
 * See a full list of supported triggers at https://firebase.google.com/docs/functions
 */

const {setGlobalOptions} = require("firebase-functions");
const {onRequest} = require("firebase-functions/https");
const logger = require("firebase-functions/logger");

// For cost control, you can set the maximum number of containers that can be
// running at the same time. This helps mitigate the impact of unexpected
// traffic spikes by instead downgrading performance. This limit is a
// per-function limit. You can override the limit for each function using the
// `maxInstances` option in the function's options, e.g.
// `onRequest({ maxInstances: 5 }, (req, res) => { ... })`.
// NOTE: setGlobalOptions does not apply to functions using the v1 API. V1
// functions should each use functions.runWith({ maxInstances: 10 }) instead.
// In the v1 API, each function can only serve one request per container, so
// this will be the maximum concurrent request count.
setGlobalOptions({ maxInstances: 10 });

// Create and deploy your first functions
// https://firebase.google.com/docs/functions/get-started

// exports.helloWorld = onRequest((request, response) => {
//   logger.info("Hello logs!", {structuredData: true});
//   response.send("Hello from Firebase!");
// });

//-------------------------------------------------------------------------------------------------------------------------------------

const {onCall, HttpsError} = require('firebase-functions/v2/https');
const {initializeApp, cert} = require('firebase-admin/app');
const {getMessaging} = require('firebase-admin/messaging');
const serviceAccount = require('./service_account_key_functions.json');

// Inicializar Firebase Admin SDK para acceder a servicios de Firebase
initializeApp({
  credential: cert(serviceAccount)
});

// Function equivalente a tu endpoint /api/pagos
//miHttp contiene los datos que se enviaron desde la funcion enviarPago
exports.enviarPago = onCall(async (miHttp) => {
    console.log('-----------------------------------------------------------------------------------');
    console.log('onCall fue invocado');
  try {
    const miPagoRequest = miHttp.data; 
    
    // Validar PagoRequest (igual que en Ktor)
    if (!miPagoRequest) {
      throw new HttpsError('invalid-argument', 'miPagoRequest inválido o faltante');
    }
    if (!miPagoRequest.pago) {
      throw new HttpsError('invalid-argument', 'El campo de "miPagoRequest.pago" no existe');
    }
    if (!miPagoRequest.tokensEncargadosActivos) {
      throw new HttpsError('invalid-argument', 'El campo de "miPagoRequest.tokensEncargadosActivos" no existe');
    }

    // Validar tokens (si tokensEncargadosActivos no es un arreglo o si no tiene ningún elmento emitir Error)
    if (!Array.isArray(miPagoRequest.tokensEncargadosActivos) || miPagoRequest.tokensEncargadosActivos.length === 0) {
      throw new HttpsError('invalid-argument', 'No hay encargados activos para enviar el pago');
    }

    const { pago, tokensEncargadosActivos } = miPagoRequest;
    
    // Log información (equivalente a println)
    console.log('Pago recibido para enviar:');
    console.log(`Entidad: ${pago.entidad}`);
    console.log(`Monto: S/${pago.monto}`);
    console.log(`De: ${pago.nombre}`);
    console.log(`Cod: ${pago.codigo}`);
    console.log(`Tokens activos: ${tokensEncargadosActivos.length}`);
    tokensEncargadosActivos.forEach(elemento => {
      console.log("  "+ elemento)
    });
   
    //Parsear miPagoRequest a MensajeFCM
    // Crear mensajes FCM (equivalente a convertirToMessagesFCM)
    //FCM tiene una estrcutura específica: token y data
    const lMensajes = tokensEncargadosActivos.map(tokenEncargado => ({
      token: tokenEncargado,
      data: {     
        id: pago.id?.toString() || '0',
        entidad: pago.entidad || '',
        nombre: pago.nombre || '',
        monto: pago.monto || '',
        tiempo: pago.tiempo || '',
        codigo: pago.codigo || '',

        //Datos para mostrar la notificación al cliente. Verificamos si pago.codigo es nulo o vacio antes de agregarlo
        title: 'FCM - Pago Recibido',
        body: `${pago.entidad}: Recibiste S/${pago.monto} de ${pago.nombre}${pago.codigo ? ` | Cod: ${pago.codigo}` : ''}`
      },
      // Para notificaciones urgentes/tiempo real
      android: { 
        priority: 'high' 
      }
    }));

    // Enviar mensajes (equivalente a tu coroutineScope)
    const miFCM = getMessaging(); //objeto FCM
    const aPromesas = lMensajes.map(mensaje => 
      //Si el envío es exitoso, FCM devuelve un objeto Promise con el ID de mensaje enviado
      miFCM.send(mensaje).catch(error => ({ error: error.message })) //error.message, message es una propiedad del objeto error
    );
    
    //Esperar a que todas las pomesas se resuelvan, pero si alguna se rechaza, el flujo salta al catch si existe
    const resultados = await Promise.all(aPromesas);
    
    // Obtener el número de resultados exitosos 
    const exitosos = resultados.filter(resultado => !resultado.error).length;
    // Contiene los resultados que no fueron exitosos
    const errores = resultados.filter(resultado => resultado.error);

    // Respuesta según resultados (igual que tu lógica) Devolver JSON
    if (exitosos === tokensEncargadosActivos.length) {
      console.log('Pago enviado exitosamente a todos los encargados');
      return {
        success: true,
        mensaje: 'Pago enviado exitosamente',
        total_enviados: exitosos,
        detalles_pago: {
          entidad: pago.entidad,
          monto: pago.monto,
          tiempo: pago.tiempo
        }
      };
    } else if (exitosos > 0) {
      console.log(`Pago enviado parcialmente: ${exitosos} de ${tokensEncargadosActivos.length}`);
      return {
        success: false,
        mensaje: 'Pago enviado parcialmente',
        total_enviados: exitosos,
        total_encargados: tokensEncargadosActivos.length,
        errores: errores
      };
    } else {
      console.log('Fallo al enviar el pago a todos los encargados');
      throw new HttpsError('internal', 'No se pudo enviar el pago a ningún encargado', errores);
    }

  } catch (error) {
    console.error('Error en el procesamiento del pago:', error);
    
    if (error instanceof HttpsError) {
      throw error;
    }
    
    throw new HttpsError('internal', 'Error al procesar el pago', error.message);
  }
  finally{
    console.log('-----------------------------------------------------------------------------------');
  }
});