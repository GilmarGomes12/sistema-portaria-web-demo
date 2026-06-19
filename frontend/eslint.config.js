// @ts-check
const eslint = require("@eslint/js");
const { defineConfig } = require("eslint/config");
const tseslint = require("typescript-eslint");
const angular = require("angular-eslint");

module.exports = defineConfig([
  {
    files: ["**/*.ts"],
    extends: [
      eslint.configs.recommended,
      tseslint.configs.recommended,
      tseslint.configs.stylistic,
      angular.configs.tsRecommended,
    ],
    processor: angular.processInlineTemplates,
    rules: {
      "@angular-eslint/directive-selector": [
        "error",
        {
          type: "attribute",
          prefix: "app",
          style: "camelCase",
        },
      ],
      "@angular-eslint/component-selector": [
        "error",
        {
          type: "element",
          prefix: "app",
          style: "kebab-case",
        },
      ],
    },
  },
  {
    files: ["**/*.html"],
    extends: [
      angular.configs.templateRecommended,
      angular.configs.templateAccessibility,
    ],
    rules: {
      // Configura explicitamente os componentes de label para evitar divergências
      // entre versões do angular-eslint em ambientes diferentes (local vs CI).
      // Mantém apenas o <label> nativo — mat-label dentro de mat-form-field
      // não precisa de associação explícita pois o Angular Material já faz isso.
      "@angular-eslint/template/label-has-associated-control": ["error", {
        labelComponents: [{ selector: "label", inputs: ["for", "htmlFor"] }],
        controlComponents: ["input", "meter", "output", "progress", "select", "textarea"],
        checkIds: false
      }]
    },
  }
]);
