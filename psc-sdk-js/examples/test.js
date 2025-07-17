console.log('Prueba de salida');

async function test() {
    console.log('Función test ejecutada');
    return 'OK';
}

console.log('Antes de llamar a test');
test().then(result => {
    console.log('Resultado:', result);
}).catch(error => {
    console.error('Error:', error);
});
console.log('Después de llamar a test');