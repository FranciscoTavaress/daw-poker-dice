describe('Login Component', () => {

    beforeEach(() => {
        cy.visit('/login')
    })

    it('deve renderizar corretamente o formulário de login', () => {
        cy.contains('h2', 'Login').should('be.visible')

        cy.get('input[name="username"]').should('be.visible')
        cy.get('input[name="password"]').should('be.visible')

        cy.get('button[type="submit"]').should('contain.text', 'Login')
    })

    it('deve permitir escrever username e password', () => {
        cy.get('input[name="username"]')
            .type('testuser')
            .should('have.value', 'testuser')

        cy.get('input[name="password"]')
            .type('password123')
            .should('have.value', 'password123')
    })

    it('deve mostrar erro quando submete com campos inválidos', () => {
        cy.get('input[name="username"]').type('a')
        cy.get('input[name="password"]').type('b')

        cy.get('button[type="submit"]').click()

        cy.get('.login-error')
            .should('be.visible')
            .and('not.be.empty')
    })

})
