/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula-analysis-kissat.
 *
 * formula-analysis-kissat is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula-analysis-kissat is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula-analysis-kissat. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula-analysis-kissat> for further information.
 */

package de.featjar.analysis.kissat.computation;

import java.util.Arrays;
import java.util.List;

import de.featjar.analysis.kissat.solver.KissatSolver;
import de.featjar.base.computation.ComputeConstant;
import de.featjar.base.computation.Dependency;
import de.featjar.base.computation.IComputation;
import de.featjar.base.computation.Progress;
import de.featjar.base.data.Result;
import de.featjar.formula.VariableMap;
import de.featjar.formula.assignment.BooleanAssignment;
import de.featjar.formula.assignment.BooleanAssignmentList;
import de.featjar.formula.assignment.BooleanSolution;

public class ComputeCoreKissat extends AKissatAnalysis<BooleanAssignmentList> {
    protected static final Dependency<BooleanAssignment> VARIABLES_OF_INTEREST =
            Dependency.newDependency(BooleanAssignment.class);

     public ComputeCoreKissat(IComputation<BooleanAssignmentList> cnfFormula) {
        super(cnfFormula,  new ComputeConstant<>(new BooleanAssignment()));
    }

    public ComputeCoreKissat(ComputeCoreKissat other) {
        super(other);
    }

    @Override
    public Result<BooleanAssignmentList> compute(List<Object> dependencyList, Progress progress) {
        KissatSolver solver = initializeSolver(dependencyList);
        BooleanAssignment variablesOfInterest = VARIABLES_OF_INTEREST.get(dependencyList);
        VariableMap variableMap = solver.getFormula().getVariableMap();
        int variableCount = variableMap.size();

        Result<BooleanAssignmentList> firstSolution = solver.getSolution(1);
        if (firstSolution.isEmpty()) {
            if (!firstSolution.hasProblems() && !solver.isTimeoutOccurred() ) {
                return Result.of(new BooleanAssignmentList(variableMap));
            } else {
                return firstSolution.nullify();
            }
        }        

        // Result<Boolean> hasSolution = solver.hasSolution();
        // if (hasSolution.isEmpty()) {
        //     return hasSolution.nullify();
        // } else if (hasSolution.valueEquals(Boolean.FALSE)) {
        //     return Result.of(new BooleanAssignmentList(variableMap));
        // }

        int[] originalAssignment = firstSolution.get().getFirst().get();
        int[] potentialCore = Arrays.copyOf(originalAssignment, variableCount);

         if (!variablesOfInterest.isEmpty()) {
            for (int l : variablesOfInterest.get()) {
                potentialCore[l - 1] = 0;
            }
        }

        BooleanAssignment core = new BooleanAssignment();
        for (int i = 0; i < variableCount; i++) {
            final int l = potentialCore[i];
            if (l != 0) {
                solver.getFormula().getAll().add(new BooleanAssignment(-l));
                Result<BooleanAssignmentList> newSolution = solver.getSolution(1);
                solver.getFormula().remove();
                if (newSolution.isEmpty()) {
                    if (!newSolution.hasProblems() && !solver.isTimeoutOccurred() ) {
                        solver.getFormula().add(new BooleanAssignment(l));
                        core = core.addAll(l);      
                    }
                } else {
                    BooleanSolution.removeConflictsInplace(potentialCore, newSolution.get().getFirst().get());
               }
            }
        }

        return Result.of(new BooleanAssignmentList(variableMap, core));    
    }
}
