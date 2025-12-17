
describe('About Component', () => {
  it('deve renderizar corretamente a seção About', () => {
    cy.visit('http://localhost:5173'); 

    cy.get('.about-title').should('contain.text', 'About');
  });

  it('deve alternar entre as abas de Gameplay Overview e About this Project', () => {
    cy.visit('http://localhost:5173');

    cy.get('.about-tab-btn')
      .contains('Gameplay Overview')
      .should('have.class', 'about-tab-btn-active');

    
    cy.get('.about-content-title').contains('Gameplay Overview').should('be.visible'); // verificamos se o conteúdo da "Gameplay Overview" é exibido

    
    cy.get('.about-tab-btn').contains('About this Project').click(); // clicamos na aba "About this Project"

    
    cy.get('.about-tab-btn')
      .contains('About this Project')
      .should('have.class', 'about-tab-btn-active'); // verificamos se a aba "About this Project" esta ativa


    cy.get('.about-content-title').contains('About this Project').should('be.visible');

    
    cy.get('.about-content-title').contains('Gameplay Overview').should('not.exist'); // verificamos que o conteúdo de "Gameplay Overview" não está mais visível
  });

  it('deve ter um link para Wikipedia na aba de Gameplay', () => {
    cy.visit('http://localhost:5173');


    cy.get('.about-tab-btn').contains('Gameplay Overview').click();

    
    cy.get('.about-link')
      .should('have.attr', 'href', 'https://en.wikipedia.org/wiki/Poker_dice')
      .and('have.attr', 'target', '_blank'); // verificamos se o link para wikipedia está presente
  });
});
