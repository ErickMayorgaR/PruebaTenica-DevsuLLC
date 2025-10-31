Feature: Prueba de Integración entre Microservicios de Clientes y Cuentas

  Background:
    * url clientesBaseUrl
    * def cuentasUrl = cuentasBaseUrl
    # Genera un ID único de máximo 14 caracteres (10 del timestamp + 4 aleatorios)
    * def getUniqueId = function(){ var ts = java.lang.System.currentTimeMillis().toString(); var tsShort = ts.substring(ts.length - 10); var random = Math.floor(Math.random() * 10000); return tsShort + random }

  Scenario: Crear cliente y cuenta asociada - Flujo completo de integración
    * def uniqueId = getUniqueId()
    * def clienteNombre = 'Juan Pérez Test ' + uniqueId
    * def clienteIdentificacion = 'DNI-' + uniqueId
    
    # 1. Crear un nuevo cliente en el microservicio de Clientes
    Given url clientesBaseUrl
    And path '/clientes'
    And request { nombre: '#(clienteNombre)', genero: 'Masculino', edad: 30, identificacion: '#(clienteIdentificacion)', direccion: 'Calle Principal 123', telefono: '555-3031', contrasena: 'password123', estado: true }
    When method POST
    Then status 201
    And match response.nombre == clienteNombre
    And match response.identificacion == clienteIdentificacion
    And match response.estado == true
    And match response.idCliente == '#present'
    * def clienteId = response.idCliente
    * def clienteIdPersona = response.idPersona
    * print 'Cliente creado - ID:', clienteId, 'IDPersona:', clienteIdPersona

    # 2. Verificar que el cliente fue creado correctamente usando el ID devuelto
    Given url clientesBaseUrl
    And path '/clientes', clienteId
    When method GET
    Then status 200
    And match response.idCliente == clienteId
    And match response.idPersona == clienteIdPersona
    And match response.nombre == clienteNombre
    And match response.identificacion == clienteIdentificacion
    * print 'Cliente verificado correctamente con datos devueltos'

    # 3. Crear una cuenta asociada al cliente usando el ID real devuelto
    * def cuentaNumero = 'CTA-' + uniqueId
    Given url cuentasUrl
    And path '/cuentas'
    And request { numeroCuenta: '#(cuentaNumero)', tipoCuenta: 'Ahorros', saldoInicial: 1000.00, idCliente: '#(clienteId)', estado: true }
    When method POST
    Then status 201
    And match response.numeroCuenta == cuentaNumero
    And match response.tipoCuenta == 'Ahorros'
    And match response.saldoInicial == 1000.00
    And match response.idCliente == clienteId
    And match response.estado == true
    And match response.idCuenta == '#present'
    * def cuentaId = response.idCuenta
    * def cuentaNumeroCuenta = response.numeroCuenta
    * print 'Cuenta creada - ID:', cuentaId, 'Número:', cuentaNumeroCuenta, 'para Cliente ID:', clienteId

    # 4. Verificar que la cuenta fue creada correctamente usando los IDs devueltos
    Given url cuentasUrl
    And path '/cuentas', cuentaId
    When method GET
    Then status 200
    And match response.idCuenta == cuentaId
    And match response.numeroCuenta == cuentaNumeroCuenta
    And match response.idCliente == clienteId
    And match response.saldoInicial == 1000.00
    And match response.tipoCuenta == 'Ahorros'
    * print 'Cuenta verificada correctamente con ID real:', cuentaId

    # 5. Obtener todas las cuentas del cliente usando el ID devuelto anteriormente
    Given url cuentasUrl
    And path '/cuentas/cliente', clienteId
    When method GET
    Then status 200
    And match response == '#array'
    And match each response contains { idCliente: '#(clienteId)' }
    And match response[*].idCuenta contains cuentaId
    And match response[*].numeroCuenta contains cuentaNumeroCuenta
    * print 'Cuentas del cliente ID', clienteId, ':', response.length, 'cuenta(s) encontrada(s)'

    # 6. Actualizar el saldo de la cuenta usando los valores reales devueltos
    Given url cuentasUrl
    And path '/cuentas', cuentaId
    And request { numeroCuenta: '#(cuentaNumeroCuenta)', tipoCuenta: 'Ahorros', saldoInicial: 1500.00, idCliente: '#(clienteId)', estado: true }
    When method PUT
    Then status 200
    And match response.idCuenta == cuentaId
    And match response.numeroCuenta == cuentaNumeroCuenta
    And match response.saldoInicial == 1500.00
    And match response.idCliente == clienteId
    * print 'Cuenta actualizada - ID:', cuentaId, 'Nuevo saldo:', response.saldoInicial

  Scenario: Verificar manejo de errores - Cliente inexistente
    * def uniqueId = getUniqueId()
    * def cuentaNumero = 'ERR-' + uniqueId
    # Intentar crear una cuenta con un ID de cliente que no existe
    Given url cuentasUrl
    And path '/cuentas'
    And request { numeroCuenta: '#(cuentaNumero)', tipoCuenta: 'Corriente', saldoInicial: 500.00, idCliente: 99999999, estado: true }
    When method POST
    Then status 404
    * print 'Error esperado al crear cuenta con cliente inexistente'

  Scenario: Crear múltiples cuentas para un cliente
    * def uniqueId = getUniqueId()
    * def clienteNombre = 'María González ' + uniqueId
    * def clienteIdentificacion = 'MG-' + uniqueId
    
    # 1. Crear un cliente y obtener su ID real
    Given url clientesBaseUrl
    And path '/clientes'
    And request { nombre: '#(clienteNombre)', genero: 'Femenino', edad: 28, identificacion: '#(clienteIdentificacion)', direccion: 'Avenida Secundaria 456', telefono: '555-3032', contrasena: 'password456', estado: true }
    When method POST
    Then status 201
    And match response.nombre == clienteNombre
    And match response.identificacion == clienteIdentificacion
    And match response.idCliente == '#present'
    * def clienteId2 = response.idCliente
    * def clienteIdPersona2 = response.idPersona
    * print 'Cliente creado - ID:', clienteId2, 'IDPersona:', clienteIdPersona2

    # 2. Crear primera cuenta de Ahorros usando el ID real del cliente
    * def cuentaAhorrosNumero = 'AHO-' + uniqueId
    Given url cuentasUrl
    And path '/cuentas'
    And request { numeroCuenta: '#(cuentaAhorrosNumero)', tipoCuenta: 'Ahorros', saldoInicial: 2000.00, idCliente: '#(clienteId2)', estado: true }
    When method POST
    Then status 201
    And match response.numeroCuenta == cuentaAhorrosNumero
    And match response.tipoCuenta == 'Ahorros'
    And match response.idCliente == clienteId2
    And match response.saldoInicial == 2000.00
    And match response.idCuenta == '#present'
    * def cuentaAhorrosId = response.idCuenta
    * def cuentaAhorrosNumReal = response.numeroCuenta
    * print 'Cuenta de Ahorros creada - ID:', cuentaAhorrosId, 'Número:', cuentaAhorrosNumReal

    # 3. Crear segunda cuenta Corriente usando el mismo ID real del cliente
    * def cuentaCorrienteNumero = 'COR-' + uniqueId
    Given url cuentasUrl
    And path '/cuentas'
    And request { numeroCuenta: '#(cuentaCorrienteNumero)', tipoCuenta: 'Corriente', saldoInicial: 3000.00, idCliente: '#(clienteId2)', estado: true }
    When method POST
    Then status 201
    And match response.numeroCuenta == cuentaCorrienteNumero
    And match response.tipoCuenta == 'Corriente'
    And match response.idCliente == clienteId2
    And match response.saldoInicial == 3000.00
    And match response.idCuenta == '#present'
    * def cuentaCorrienteId = response.idCuenta
    * def cuentaCorrienteNumReal = response.numeroCuenta
    * print 'Cuenta Corriente creada - ID:', cuentaCorrienteId, 'Número:', cuentaCorrienteNumReal

    # 4. Verificar que el cliente tiene las cuentas creadas (puede tener cuentas adicionales automáticas)
    Given url cuentasUrl
    And path '/cuentas/cliente', clienteId2
    When method GET
    Then status 200
    And match response == '#array'
    And match each response contains { idCliente: '#(clienteId2)' }
    And match response[*].idCuenta contains cuentaAhorrosId
    And match response[*].idCuenta contains cuentaCorrienteId
    And match response[*].numeroCuenta contains cuentaAhorrosNumReal
    And match response[*].numeroCuenta contains cuentaCorrienteNumReal
    * print 'Cliente ID', clienteId2, 'tiene', response.length, 'cuentas (incluyendo cuentas automáticas si existen)'

  Scenario: Listar todos los clientes y sus cuentas
    # 1. Obtener lista de todos los clientes
    Given url clientesBaseUrl
    And path '/clientes'
    When method GET
    Then status 200
    And match response == '#array'
    * print 'Total de clientes:', response.length

    # 2. Obtener lista de todas las cuentas
    Given url cuentasUrl
    And path '/cuentas'
    When method GET
    Then status 200
    And match response == '#array'
    * print 'Total de cuentas:', response.length
