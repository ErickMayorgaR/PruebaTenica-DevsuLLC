function fn() {
  // Eventualmente se puede cambiar la configuracion para varios ambientes
  // por medio de una variable que obtenga un valor del env como 'karate.env'

  var config = {
    clientesBaseUrl: 'http://localhost:8081',
    cuentasBaseUrl: 'http://localhost:8082'
  };
  
  karate.configure('connectTimeout', 10000);
  karate.configure('readTimeout', 10000);
  
  return config;
}
