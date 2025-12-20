describe('Register Component', () => {

    beforeEach(() => {
        cy.visit('/register')
    })

    it('deve renderizar corretamente o formulário de registo', () => {
        cy.contains('h2', 'Register').should('be.visible')

        cy.get('.register-form-input').should('have.length', 3)

        cy.get('.register-submit-btn')
            .should('be.visible')
            .and('contain.text', 'Register')
    })

    it('deve permitir preencher todos os campos', () => {
        cy.get('.register-form-input').eq(0)
            .type('newuser')
            .should('have.value', 'newuser')

        cy.get('.register-form-input').eq(1)
            .type('password123')
            .should('have.value', 'password123')

        cy.get('.register-form-input').eq(2)
            .type('INVITE-123')
            .should('have.value', 'INVITE-123')
    })

    it('deve mostrar erro ao submeter com dados inválidos', () => {
        cy.get('.register-form-input').eq(0).type('a')
        cy.get('.register-form-input').eq(1).type('b')
        cy.get('.register-form-input').eq(2).type('INVITE')

        cy.get('.register-submit-btn').click()

        cy.get('.register-error')
            .should('be.visible')
            .and('not.be.empty')
    })

})
