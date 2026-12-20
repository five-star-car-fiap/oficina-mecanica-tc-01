INSERT INTO `user` (
    name, cpf, cnpj, phone, email,
    street, number, complement, zip_code, neighborhood, city, state
) VALUES
      ('Beatriz Ramos', '49628173022', NULL, '11900000021', 'beatriz.ramos@example.com',
       'Rua das Magnólias', '124', 'Apto 32', '05417000', 'Pinheiros', 'São Paulo', 'SP'),

      ('Padaria Pão de Canela Ltda', NULL, '64257031000105', '41900000022', 'pao.de.canela@example.com',
       'Rua do Ipê', '85', 'Loja 1', '80030000', 'Centro Cívico', 'Curitiba', 'PR'),

      ('Lucas Mendes', '49628173103', NULL, '31900000023', 'lucas.mendes@example.com',
       'Rua das Amendoeiras', '203', NULL, '30140000', 'Savassi', 'Belo Horizonte', 'MG'),

      ('Editora Páginas do Sul Ltda', NULL, '64257032000150', '51900000024', 'paginas.do.sul@example.com',
       'Rua do Cedro', '46', 'Sala 204', '90040000', 'Bom Fim', 'Porto Alegre', 'RS'),

      ('Helena Duarte', '49628173294', NULL, '21900000025', 'helena.duarte@example.com',
       'Rua das Conchas', '17A', NULL, '22250000', 'Botafogo', 'Rio de Janeiro', 'RJ'),

      ('Floricultura Jardim de Abril Ltda', NULL, '64257033000102', '61900000026', 'jardim.de.abril@example.com',
       'Quadra 206 Norte', '12', 'Loja B', '70844030', 'Asa Norte', 'Brasília', 'DF'),

      ('Vinícius Rocha', '49628173375', NULL, '47900000027', 'vinicius.rocha@example.com',
       'Estrada das Araucárias', NULL, 'Km 4', '89200000', NULL, 'Joinville', 'SC'),

      ('Ateliê Linha de Algodão Ltda', NULL, '64257034000149', '27900000028', 'linha.de.algodao@example.com',
       'Rua das Garças', '90', 'Sala 3', '29090000', 'Jardim Camburi', 'Vitória', 'ES'),

      ('Isabela Martins', '49628173456', NULL, '71900000029', 'isabela.martins@example.com',
       'Travessa das Pedras', '8', 'Casa 2', '40140000', 'Barra', 'Salvador', 'BA'),

      ('Papelaria Ponto de Cor Ltda', NULL, '64257035000193', '81900000030', 'ponto.de.cor@example.com',
       'Rua do Comércio', '315', NULL, '50030000', 'Santo Antônio', 'Recife', 'PE'),

      ('André d''Ávila', '49628173537', NULL, '85900000031', 'andre.davila@example.com',
       'Rua dos Coqueiros', '72', 'Apto 11', '60165000', 'Meireles', 'Fortaleza', 'CE'),

      ('Café Grão da Serra Ltda', NULL, '64257036000138', '62900000032', 'grao.da.serra@example.com',
       'Avenida das Palmeiras', '440', 'Loja 2', '74150000', 'Setor Marista', 'Goiânia', 'GO'),

      ('Natália Freitas', '49628173618', NULL, '92900000033', 'natalia.freitas@example.com',
       'Rua dos Jatobás', '56', NULL, '69057000', 'Adrianópolis', 'Manaus', 'AM'),

      ('Estúdio Aurora Design Ltda', NULL, '64257037000182', '48900000034', 'aurora.design@example.com',
       'Rua do Mirante', '110', 'Sala 301', '88015000', 'Centro', 'Florianópolis', 'SC'),

      ('Pedro Henrique Lima', '49628173707', NULL, '91900000035', 'pedro.lima@example.com',
       'Passagem das Mangueiras', '23', NULL, '66055000', 'Nazaré', 'Belém', 'PA'),

      ('Livraria Horizonte Aberto Ltda', NULL, '64257038000127', '84900000036', 'horizonte.aberto@example.com',
       'Rua das Dunas', '186', 'Loja A', '59090000', 'Ponta Negra', 'Natal', 'RN'),

      ('Sofia Almeida', '49628173880', NULL, '83900000037', 'sofia.almeida@example.com',
       'Rua das Bromélias', '64', NULL, '58039000', 'Manaíra', 'João Pessoa', 'PB'),

      ('Mercado Semente Verde Ltda', NULL, '64257039000171', '82900000038', 'semente.verde@example.com',
       'Avenida do Mar', '520', 'Box 6', '57035000', 'Ponta Verde', 'Maceió', 'AL'),

      ('Gabriel Torres', '49628173960', NULL, '79900000039', 'gabriel.torres@example.com',
       'Travessa do Sol', NULL, NULL, NULL, 'Atalaia', 'Aracaju', 'SE'),

      ('Transportadora Rota Clara Ltda', NULL, '64257040000104', '67900000040', 'rota.clara@example.com',
       'Avenida das Indústrias', '1080', 'Galpão 4', '79008000', 'Centro', 'Campo Grande', 'MS');
INSERT INTO vehicle (
    plate, model, color, manufacturing_year
) VALUES
      ('ABC1D23', 'Honda Civic', 'Preto', 2020),
      ('DEF2G45', 'Toyota Corolla', 'Branco', 2022),
      ('GHI3J67', 'Volkswagen Golf', 'Prata', 2019),
      ('JKL4M89', 'Chevrolet Onix', 'Vermelho', 2023),
      ('MNO5P12', 'Hyundai HB20', 'Azul', 2021),
      ('PQR6S34', 'Fiat Argo', 'Branco', 2020),
      ('STU7V56', 'Jeep Renegade', 'Cinza', 2022),
      ('VWX8Y90', 'Ford Ka', 'Preto', 2018),
      ('YZA9B12', 'Nissan Kicks', 'Prata', 2023),
      ('BCD0E34', 'Renault Kwid', 'Vermelho', 2021),
      ('EFG1H56', 'Volkswagen Polo', 'Azul', 2022),
      ('HIJ2K78', 'Toyota Yaris', 'Branco', 2020),
      ('KLM3N90', 'Honda HR-V', 'Cinza', 2023),
      ('NOP4Q12', 'Chevrolet Tracker', 'Preto', 2021),
      ('QRS5T34', 'Fiat Cronos', 'Prata', 2019),
      ('TUV6W56', 'Hyundai Creta', 'Branco', 2024),
      ('WXY7Z89', 'Jeep Compass', 'Azul', 2022),
      ('ZAB8C01', 'BMW 320i', 'Preto', 2023),
      ('CDE9F23', 'Mercedes-Benz C180', 'Prata', 2020),
      ('FGH0I45', 'Audi A3', 'Branco', 2021),
      ('IJK1L67', 'Volkswagen T-Cross', 'Cinza', 2024),
      ('LMN2O89', 'Toyota Hilux', 'Preto', 2019),
      ('OPQ3R01', 'Chevrolet S10', 'Branco', 2022),
      ('RST4U23', 'Fiat Toro', 'Vermelho', 2023),
      ('UVW5X45', 'Honda Fit', 'Prata', 2017),
      ('XYZ6A78', 'Ford Ranger', 'Azul', 2021),
      ('ABC7D90', 'Renault Duster', 'Cinza', 2020),
      ('DEF8G12', 'Nissan Versa', 'Branco', 2022),
      ('GHI9J34', 'Hyundai Tucson', 'Preto', 2018),
      ('JKL0M56', 'Porsche 911', 'Vermelho', 2024);