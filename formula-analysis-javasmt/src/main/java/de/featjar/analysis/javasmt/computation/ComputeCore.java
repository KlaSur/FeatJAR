/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula-analysis-javasmt.
 *
 * formula-analysis-javasmt is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula-analysis-javasmt is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula-analysis-javasmt. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula-analysis-javasmt> for further information.
 */
package de.featjar.analysis.javasmt.computation;

import de.featjar.analysis.javasmt.solver.FormulaToJavaSMT.VariableReference;
import de.featjar.analysis.javasmt.solver.JavaSMTFormula;
import de.featjar.analysis.javasmt.solver.JavaSMTSolver;
import de.featjar.base.computation.ComputeConstant;
import de.featjar.base.computation.Dependency;
import de.featjar.base.computation.IComputation;
import de.featjar.base.computation.Progress;
import de.featjar.base.data.Result;
import de.featjar.formula.assignment.Assignment;
import de.featjar.formula.assignment.ValueAssignment;
import de.featjar.formula.structure.term.value.Variable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.sosy_lab.java_smt.SolverContextFactory.Solvers;
import org.sosy_lab.java_smt.api.Formula;

/**
 * Finds core features.
 *
 * @author Sebastian Krieter
 * @author Klara Surmeier
 */
public class ComputeCore extends AJavaSMTAnalysis<ValueAssignment> {
    public static final Dependency<VariableNamesList> VARIABLES_OF_INTEREST =
            Dependency.newDependency(VariableNamesList.class);

    public ComputeCore(IComputation<? extends JavaSMTFormula> formula) {
        super(formula, new ComputeConstant<>(new VariableNamesList()));
    }

    protected ComputeCore(AJavaSMTAnalysis<ValueAssignment> other) {
        super(other);
    }

    @Override
    public Result<ValueAssignment> compute(List<Object> dependencyList, Progress progress) {
        Result<JavaSMTSolver> solverResult = getCompatibleSolver(dependencyList, Solvers.Z3);
        if (solverResult.isEmpty()) {
            return solverResult.nullify();
        }

        JavaSMTSolver solver = solverResult.get();
        JavaSMTFormula formula = FORMULA.get(dependencyList);
        List<String> variablesOfInterest = VARIABLES_OF_INTEREST.get(dependencyList);

        // if VARIABLES_OF_INTEREST is not defined, find core features by looking at all variables in the formula
        List<VariableReference> variablesToJavaSMT = new ArrayList<>();
        if (!variablesOfInterest.isEmpty()) {
            variablesToJavaSMT =
                solver.getSolverFormula().getTranslator().getMappings(variablesOfInterest);
        } else {
            variablesToJavaSMT =
                solver.getSolverFormula().getTranslator().getMappings(formula.getVariableMap().getVariableNames());
        }

        // only keep non-boolean variables since Z3 cannot optimize boolean variables
        variablesToJavaSMT = variablesToJavaSMT.stream().filter(variableReference -> !(variableReference.getVariable()
            .getType() == Boolean.class)).collect(Collectors.toList());

        // find minimal and maximal values for every requested variable
        Map<Variable, Object> variabelsToMinimalRanges = new HashMap<Variable, Object>();
        Map<Variable, Object> variabelsToMaximalRanges = new HashMap<Variable, Object>();
        for (VariableReference variableToJavaSMT : variablesToJavaSMT) {
            Formula javaSMTVariable = variableToJavaSMT.getJavaSmtVariable();

            Object minimalRange = solver.minimize(javaSMTVariable);
            Object maximalRange = solver.maximize(javaSMTVariable);

            variabelsToMinimalRanges.put(variableToJavaSMT.getVariable(), minimalRange);
            variabelsToMaximalRanges.put(variableToJavaSMT.getVariable(), maximalRange);
        }

        // check for variables which have the same minimal and maximal value
        LinkedHashMap<String, Object> coreVariableRanges = new LinkedHashMap<String, Object>();
        for (Map.Entry<Variable, Object> variableToMinimalRange : variabelsToMinimalRanges.entrySet()) {
            Variable variable = variableToMinimalRange.getKey();
            Object minimalRange = variableToMinimalRange.getValue();

            if (variabelsToMaximalRanges.get(variable).equals(minimalRange)) {
                coreVariableRanges.put(variable.getName(), minimalRange);
            }
        }

        return Result.ofNullable((new de.featjar.formula.assignment.ValueAssignment(
            new Assignment(coreVariableRanges), formula.getVariableMap())));
    }
}
