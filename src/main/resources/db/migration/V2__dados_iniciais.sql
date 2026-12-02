INSERT INTO categoria (nome, descricao) VALUES
    ('Programação', 'Boas práticas, linguagens e técnicas de programação'),
    ('Engenharia de Software', 'Arquitetura, design e processos de desenvolvimento'),
    ('Algoritmos', 'Algoritmos e estruturas de dados');

INSERT INTO autor (nome, nacionalidade) VALUES
    ('Robert C. Martin', 'Americana'),
    ('Martin Fowler', 'Britânica'),
    ('Eric Evans', 'Americana'),
    ('Kent Beck', 'Americana'),
    ('Aditya Y. Bhargava', NULL);

INSERT INTO livro (titulo, isbn, ano_publicacao, quantidade_total, quantidade_disponivel, categoria_id) VALUES
    ('Código Limpo', '9788576082675', 2009, 3, 3, (SELECT id FROM categoria WHERE nome = 'Programação')),
    ('Domain-Driven Design', '9788550800653', 2016, 2, 2, (SELECT id FROM categoria WHERE nome = 'Engenharia de Software')),
    ('Refatoração', '9788575227244', 2020, 2, 1, (SELECT id FROM categoria WHERE nome = 'Programação')),
    ('Arquitetura Limpa', '9788550804606', 2019, 1, 1, (SELECT id FROM categoria WHERE nome = 'Engenharia de Software')),
    ('Entendendo Algoritmos', '9788575225639', 2017, 2, 1, (SELECT id FROM categoria WHERE nome = 'Algoritmos')),
    ('TDD: Desenvolvimento Guiado por Testes', '9788577807246', 2010, 2, 2, (SELECT id FROM categoria WHERE nome = 'Programação'));

INSERT INTO livro_autor (livro_id, autor_id) VALUES
    ((SELECT id FROM livro WHERE isbn = '9788576082675'), (SELECT id FROM autor WHERE nome = 'Robert C. Martin')),
    ((SELECT id FROM livro WHERE isbn = '9788550800653'), (SELECT id FROM autor WHERE nome = 'Eric Evans')),
    ((SELECT id FROM livro WHERE isbn = '9788575227244'), (SELECT id FROM autor WHERE nome = 'Martin Fowler')),
    ((SELECT id FROM livro WHERE isbn = '9788575227244'), (SELECT id FROM autor WHERE nome = 'Kent Beck')),
    ((SELECT id FROM livro WHERE isbn = '9788550804606'), (SELECT id FROM autor WHERE nome = 'Robert C. Martin')),
    ((SELECT id FROM livro WHERE isbn = '9788575225639'), (SELECT id FROM autor WHERE nome = 'Aditya Y. Bhargava')),
    ((SELECT id FROM livro WHERE isbn = '9788577807246'), (SELECT id FROM autor WHERE nome = 'Kent Beck'));

INSERT INTO leitor (nome, email, tipo, logradouro, cidade, uf, cep) VALUES
    ('Carlos Pereira', 'carlos.pereira@ifes.edu.br', 'PROFESSOR', 'Avenida Vitória, 1729', 'Vitória', 'ES', '29040780'),
    ('Ana Souza', 'ana.souza@ifes.edu.br', 'ALUNO', 'Rua Sete de Setembro, 120', 'Vitória', 'ES', '29015000'),
    ('Mariana Lima', 'mariana.lima@ifes.edu.br', 'PROFESSOR', 'Avenida Hugo Musso, 500', 'Vila Velha', 'ES', '29101280'),
    ('João Oliveira', 'joao.oliveira@ifes.edu.br', 'ALUNO', 'Rua Copacabana, 45', 'Serra', 'ES', '29164010');

INSERT INTO emprestimo (livro_id, leitor_id, data_emprestimo, data_prevista_devolucao, data_devolucao, multa, status) VALUES
    ((SELECT id FROM livro WHERE isbn = '9788575227244'), (SELECT id FROM leitor WHERE email = 'carlos.pereira@ifes.edu.br'),
        DATEADD('DAY', -20, CURRENT_DATE), DATEADD('DAY', -6, CURRENT_DATE), NULL, 0.00, 'ATIVO'),
    ((SELECT id FROM livro WHERE isbn = '9788576082675'), (SELECT id FROM leitor WHERE email = 'ana.souza@ifes.edu.br'),
        DATEADD('DAY', -15, CURRENT_DATE), DATEADD('DAY', -8, CURRENT_DATE), DATEADD('DAY', -5, CURRENT_DATE), 3.00, 'DEVOLVIDO'),
    ((SELECT id FROM livro WHERE isbn = '9788575225639'), (SELECT id FROM leitor WHERE email = 'joao.oliveira@ifes.edu.br'),
        DATEADD('DAY', -2, CURRENT_DATE), DATEADD('DAY', 5, CURRENT_DATE), NULL, 0.00, 'ATIVO'),
    ((SELECT id FROM livro WHERE isbn = '9788576082675'), (SELECT id FROM leitor WHERE email = 'mariana.lima@ifes.edu.br'),
        DATEADD('DAY', -30, CURRENT_DATE), DATEADD('DAY', -16, CURRENT_DATE), DATEADD('DAY', -18, CURRENT_DATE), 0.00, 'DEVOLVIDO');
