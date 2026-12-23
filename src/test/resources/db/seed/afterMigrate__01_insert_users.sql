-- Dados fictícios para UserControllerIT. Natasha Romanoff fica reservada para o POST.
INSERT INTO `user` (
    name, cpf, cnpj, phone, email,
    street, number, complement, zip_code, neighborhood, city, state
) VALUES
    -- Busca por ID 1 e CEP com zero inicial.
    ('Steve Rogers', '49628173022', NULL, '11900000021', 'steve.rogers@example.com',
     'Rua do Escudo', '124', 'Apto 32', '05417000', 'Pinheiros', 'São Paulo', 'SP'),

    -- Pessoa jurídica com telefone fixo.
    ('Tony Stark Indústrias Ltda', NULL, '64257031000105', '4132340022', 'tony.stark@example.com',
     'Avenida do Reator Arc', '85', 'Sala 1', '80030000', 'Centro Cívico', 'Curitiba', 'PR'),

    -- Complemento opcional ausente.
    ('Bruce Banner', '49628173103', NULL, '31900000023', 'bruce.banner@example.com',
     'Rua dos Raios Gama', '203', NULL, '30140000', 'Savassi', 'Belo Horizonte', 'MG'),

    -- Identificador de e-mail com sinal de adição.
    ('Clint Barton Treinamentos Ltda', NULL, '64257032000150', '51900000024', 'clint.barton+arco@example.com',
     'Rua do Gavião Arqueiro', '46', 'Sala 204', '90040000', 'Bom Fim', 'Porto Alegre', 'RS'),

    -- Número alfanumérico.
    ('Wanda Maximoff', '49628173294', NULL, '21900000025', 'wanda.maximoff@example.com',
     'Rua da Feiticeira Escarlate', '17A', NULL, '22250000', 'Botafogo', 'Rio de Janeiro', 'RJ'),

    -- Bairro com apóstrofo e acento.
    ('Thor Odinson Energia Ltda', NULL, '64257033000102', '11900000026', 'thor.odinson@example.com',
     'Rua de Asgard', '12', 'Loja B', '01001000', 'Vila D''Ávila', 'São Paulo', 'SP'),

    -- Imóvel sem número.
    ('Sam Wilson', '49628173375', NULL, '47900000027', 'sam.wilson@example.com',
     'Estrada do Falcão', 'S/N', 'Km 4', '89200000', 'Centro', 'Joinville', 'SC'),

    -- Município com hífen.
    ('Scott Lang Tecnologia Ltda', NULL, '64257034000149', '69900000028', 'scott.lang@example.com',
     'Rua do Reino Quântico', '90', 'Sala 3', '76900000', 'Centro', 'Ji-Paraná', 'RO'),

    -- Apóstrofo no nome.
    ('T''Challa Udaku', '49628173456', NULL, '71900000029', 'tchalla.udaku@example.com',
     'Travessa de Wakanda', '8', 'Casa 2', '40140000', 'Barra', 'Salvador', 'BA'),

    -- Número com seis caracteres.
    ('Carol Danvers Aviação Ltda', NULL, '64257035000193', '81900000030', 'carol.danvers@example.com',
     'Rua da Capitã Marvel', '123456', NULL, '50030000', 'Santo Antônio', 'Recife', 'PE');
